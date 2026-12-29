package com.zyk.idletrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{goodsId}")
    public Result<Void> add(@PathVariable Long goodsId) {
        favoriteService.addFavorite(SecurityUtil.getCurrentUserId(), goodsId);
        return Result.ok();
    }

    @DeleteMapping("/{goodsId}")
    public Result<Void> remove(@PathVariable Long goodsId) {
        favoriteService.removeFavorite(SecurityUtil.getCurrentUserId(), goodsId);
        return Result.ok();
    }

    @GetMapping("/check/{goodsId}")
    public Result<Boolean> check(@PathVariable Long goodsId) {
        return Result.ok(favoriteService.isFavorite(SecurityUtil.getCurrentUserId(), goodsId));
    }

    @GetMapping("/my")
    public Result<Page<Goods>> my(@RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(favoriteService.pageMyFavorites(SecurityUtil.getCurrentUserId(), pageNum, pageSize));
    }
}
