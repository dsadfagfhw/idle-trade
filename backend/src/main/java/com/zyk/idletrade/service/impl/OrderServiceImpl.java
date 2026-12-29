package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.config.RabbitMQConfig;
import com.zyk.idletrade.dto.NotificationMessage;
import com.zyk.idletrade.dto.OrderCreateRequest;
import com.zyk.idletrade.dto.OrderVO;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.entity.Order;
import com.zyk.idletrade.mapper.GoodsMapper;
import com.zyk.idletrade.mapper.OrderMapper;
import com.zyk.idletrade.service.GoodsService;
import com.zyk.idletrade.service.OrderService;
import com.zyk.idletrade.util.RedisLockUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final GoodsMapper goodsMapper;
    private final GoodsService goodsService;
    private final RedisLockUtil redisLockUtil;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public OrderVO createOrder(Long buyerId, OrderCreateRequest request) {
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (goods.getStatus() == null || goods.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "商品已下架或已售出");
        }
        if (goods.getUserId().equals(buyerId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "不能购买自己发布的商品");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setGoodsId(goods.getId());
        order.setBuyerId(buyerId);
        order.setSellerId(goods.getUserId());
        order.setPrice(goods.getPrice());
        order.setStatus(Order.STATUS_PENDING);
        order.setRemark(request.getRemark());
        save(order);
        notifyUser(goods.getUserId(), "订单通知", "有人下单了你的商品「" + goods.getTitle() + "」，订单号 " + order.getOrderNo());
        return toVO(order, goods);
    }

    @Override
    @Transactional
    public void payOrder(Long userId, Long orderId) {
        Order order = getOrderOrThrow(orderId);
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有买家可以付款");
        }
        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "订单状态不允许付款");
        }

        // 分布式锁：同一商品的并发付款串行化，与下方原子更新形成双保险防超卖
        String lockKey = "lock:goods:pay:" + order.getGoodsId();
        String lockValue = UUID.randomUUID().toString();
        if (!redisLockUtil.tryLock(lockKey, lockValue, 10)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "系统繁忙，请稍后重试");
        }
        try {
            // 防超卖：原子地把商品从 在售(1) 改为 已售(2)，改不到说明已被抢购
            boolean sold = goodsMapper.update(null, new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, order.getGoodsId())
                    .eq(Goods::getStatus, 1)
                    .set(Goods::getStatus, 2)) > 0;
            if (!sold) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "商品已被抢购");
            }
            order.setStatus(Order.STATUS_PAID);
            updateById(order);
        } finally {
            redisLockUtil.unlock(lockKey, lockValue);
        }

        goodsService.evictDetailCache(order.getGoodsId());
        notifyUser(order.getSellerId(), "订单通知", "买家已付款，订单号 " + order.getOrderNo() + "，请尽快发货");
    }

    @Override
    public void shipOrder(Long userId, Long orderId) {
        Order order = getOrderOrThrow(orderId);
        if (!order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有卖家可以发货");
        }
        if (order.getStatus() != Order.STATUS_PAID) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "订单状态不允许发货");
        }
        order.setStatus(Order.STATUS_SHIPPED);
        updateById(order);
        notifyUser(order.getBuyerId(), "订单通知", "卖家已发货，订单号 " + order.getOrderNo() + "，请留意收货");
    }

    @Override
    public void confirmOrder(Long userId, Long orderId) {
        Order order = getOrderOrThrow(orderId);
        if (!order.getBuyerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只有买家可以确认收货");
        }
        if (order.getStatus() != Order.STATUS_SHIPPED) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "订单状态不允许确认收货");
        }
        order.setStatus(Order.STATUS_COMPLETED);
        updateById(order);
        notifyUser(order.getSellerId(), "订单通知", "买家已确认收货，订单号 " + order.getOrderNo() + "，交易完成");
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        Order order = getOrderOrThrow(orderId);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权取消该订单");
        }
        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "只有待付款订单可以取消");
        }
        order.setStatus(Order.STATUS_CANCELLED);
        updateById(order);
    }

    @Override
    public Page<OrderVO> pageMyOrders(Long buyerId, int pageNum, int pageSize) {
        Page<Order> p = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getBuyerId, buyerId)
                        .orderByDesc(Order::getCreateTime));
        return toVOPage(p);
    }

    @Override
    public Page<OrderVO> pageSoldOrders(Long sellerId, int pageNum, int pageSize) {
        Page<Order> p = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getSellerId, sellerId)
                        .orderByDesc(Order::getCreateTime));
        return toVOPage(p);
    }

    private Order getOrderOrThrow(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return order;
    }

    private String generateOrderNo() {
        return "IT" + System.currentTimeMillis()
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    /** 发送站内通知：投递到 RabbitMQ notify 队列，由消费者经 WebSocket 推送给用户 */
    private void notifyUser(Long userId, String title, String content) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DIRECT_EXCHANGE,
                RabbitMQConfig.NOTIFY_ROUTING_KEY,
                new NotificationMessage(userId, "ORDER", title, content));
    }

    private OrderVO toVO(Order order, Goods goods) {
        return OrderVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .goodsId(order.getGoodsId())
                .buyerId(order.getBuyerId())
                .sellerId(order.getSellerId())
                .price(order.getPrice())
                .status(order.getStatus())
                .remark(order.getRemark())
                .createTime(order.getCreateTime())
                .goodsTitle(goods == null ? "商品已删除" : goods.getTitle())
                .goodsImage(goods == null ? "" : goods.getImages())
                .build();
    }

    private Page<OrderVO> toVOPage(Page<Order> p) {
        List<Order> orders = p.getRecords();
        List<Long> goodsIds = orders.stream().map(Order::getGoodsId).distinct().toList();
        Map<Long, Goods> goodsMap = goodsIds.isEmpty() ? Map.of()
                : goodsMapper.selectBatchIds(goodsIds).stream()
                        .collect(Collectors.toMap(Goods::getId, g -> g));

        List<OrderVO> vos = orders.stream()
                .map(o -> toVO(o, goodsMap.get(o.getGoodsId())))
                .toList();

        Page<OrderVO> result = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        result.setRecords(vos);
        return result;
    }
}
