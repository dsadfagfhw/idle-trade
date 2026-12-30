package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.dto.GoodsCreateRequest;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.mapper.GoodsMapper;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String GOODS_CACHE_PREFIX = "goods:detail:";
    private static final Duration GOODS_CACHE_TTL = Duration.ofMinutes(10);

    @Override
    public Goods createGoods(Long userId, GoodsCreateRequest request) {
        Goods goods = new Goods();
        goods.setUserId(userId);
        goods.setCategoryId(request.getCategoryId());
        goods.setTitle(request.getTitle());
        goods.setDescription(request.getDescription());
        goods.setPrice(request.getPrice());
        goods.setOriginalPrice(request.getOriginalPrice());
        goods.setCondition(request.getCondition());
        goods.setLocation(request.getLocation());
        if (!CollectionUtils.isEmpty(request.getImages())) {
            goods.setImages(String.join(",", request.getImages()));
        }
        goods.setStatus(1);
        goods.setViewCount(0);
        save(goods);
        return goods;
    }

    @Override
    public Page<Goods> pageGoods(int pageNum, int pageSize, String keyword, Long categoryId) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Goods::getTitle, keyword);
        }
        wrapper.orderByDesc(Goods::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Goods getDetail(Long id) {
        // 缓存旁路：先查 Redis，未命中再查库并回填缓存
        String key = GOODS_CACHE_PREFIX + id;
        Goods goods = (Goods) redisTemplate.opsForValue().get(key);
        if (goods == null) {
            goods = getById(id);
            if (goods == null) {
                throw new BusinessException(ResultCode.NOT_FOUND);
            }
            redisTemplate.opsForValue().set(key, goods, GOODS_CACHE_TTL);
        }
        // 浏览数统计：卖家看自己的不计；同一用户一个月内重复看只算一次
        if (shouldCountView(goods)) {
            baseMapper.increaseViewCount(id);
            goods.setViewCount(goods.getViewCount() == null ? 1 : goods.getViewCount() + 1);
        }
        return goods;
    }

    /** 是否计入浏览：排除卖家本人，同一登录用户一个月内重复看只算一次 */
    private boolean shouldCountView(Goods goods) {
        Long viewerId = currentUserIdOrNull();
        // 卖家看自己的商品不算浏览
        if (viewerId != null && viewerId.equals(goods.getUserId())) {
            return false;
        }
        // 未登录无法去重，直接计一次
        if (viewerId == null) {
            return true;
        }
        // 登录用户：Redis SET NX + 30 天 TTL 去重（近一个月内每个用户只算一次）
        String dedupeKey = "goods:view:" + goods.getId() + ":user:" + viewerId;
        Boolean first = redisTemplate.opsForValue().setIfAbsent(dedupeKey, "1", Duration.ofDays(30));
        return Boolean.TRUE.equals(first);
    }

    private Long currentUserIdOrNull() {
        try {
            return SecurityUtil.getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Page<Goods> pageMyGoods(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getUserId, userId).orderByDesc(Goods::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Page<Goods> pageUserOnSale(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getUserId, userId)
                .eq(Goods::getStatus, 1)
                .orderByDesc(Goods::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public long countOnSaleByUser(Long userId) {
        return count(new LambdaQueryWrapper<Goods>()
                .eq(Goods::getUserId, userId)
                .eq(Goods::getStatus, 1));
    }

    @Override
    public void deleteGoods(Long userId, Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (!goods.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能删除自己发布的商品");
        }
        removeById(goodsId);
        evictDetailCache(goodsId);
    }

    @Override
    public void evictDetailCache(Long goodsId) {
        redisTemplate.delete(GOODS_CACHE_PREFIX + goodsId);
    }
}
