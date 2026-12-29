package com.zyk.idletrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.dto.GoodsCreateRequest;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @PostMapping
    public Result<Goods> create(@Valid @RequestBody GoodsCreateRequest request) {
        return Result.ok(goodsService.createGoods(SecurityUtil.getCurrentUserId(), request));
    }

    @GetMapping
    public Result<Page<Goods>> page(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long categoryId) {
        return Result.ok(goodsService.pageGoods(pageNum, pageSize, keyword, categoryId));
    }

    @GetMapping("/{id}")
    public Result<Goods> detail(@PathVariable Long id) {
        return Result.ok(goodsService.getDetail(id));
    }

    @GetMapping("/my")
    public Result<Page<Goods>> my(@RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(goodsService.pageMyGoods(SecurityUtil.getCurrentUserId(), pageNum, pageSize));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        goodsService.deleteGoods(SecurityUtil.getCurrentUserId(), id);
        return Result.ok();
    }
}
