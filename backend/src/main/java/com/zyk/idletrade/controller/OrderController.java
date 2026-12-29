package com.zyk.idletrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.dto.OrderCreateRequest;
import com.zyk.idletrade.dto.OrderVO;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.ok(orderService.createOrder(SecurityUtil.getCurrentUserId(), request));
    }

    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.payOrder(SecurityUtil.getCurrentUserId(), id);
        return Result.ok();
    }

    @PostMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.shipOrder(SecurityUtil.getCurrentUserId(), id);
        return Result.ok();
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirmOrder(SecurityUtil.getCurrentUserId(), id);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(SecurityUtil.getCurrentUserId(), id);
        return Result.ok();
    }

    @GetMapping("/my")
    public Result<Page<OrderVO>> my(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(orderService.pageMyOrders(SecurityUtil.getCurrentUserId(), pageNum, pageSize));
    }

    @GetMapping("/sold")
    public Result<Page<OrderVO>> sold(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(orderService.pageSoldOrders(SecurityUtil.getCurrentUserId(), pageNum, pageSize));
    }
}
