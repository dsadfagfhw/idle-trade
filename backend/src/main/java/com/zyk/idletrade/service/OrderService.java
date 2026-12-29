package com.zyk.idletrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zyk.idletrade.dto.OrderCreateRequest;
import com.zyk.idletrade.dto.OrderVO;
import com.zyk.idletrade.entity.Order;

public interface OrderService extends IService<Order> {

    OrderVO createOrder(Long buyerId, OrderCreateRequest request);

    void payOrder(Long userId, Long orderId);

    void shipOrder(Long userId, Long orderId);

    void confirmOrder(Long userId, Long orderId);

    void cancelOrder(Long userId, Long orderId);

    Page<OrderVO> pageMyOrders(Long buyerId, int pageNum, int pageSize);

    Page<OrderVO> pageSoldOrders(Long sellerId, int pageNum, int pageSize);
}
