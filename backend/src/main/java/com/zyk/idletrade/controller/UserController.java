package com.zyk.idletrade.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.dto.UserProfile;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.entity.User;
import com.zyk.idletrade.service.GoodsService;
import com.zyk.idletrade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final GoodsService goodsService;

    @GetMapping("/{id}")
    public Result<UserProfile> profile(@PathVariable Long id) {
        User user = userService.getByIdOrThrow(id);
        long count = goodsService.countOnSaleByUser(id);
        return Result.ok(UserProfile.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .createTime(user.getCreateTime())
                .goodsCount(count)
                .build());
    }

    @GetMapping("/{id}/goods")
    public Result<Page<Goods>> goods(@PathVariable Long id,
                                     @RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "12") int pageSize) {
        return Result.ok(goodsService.pageUserOnSale(id, pageNum, pageSize));
    }
}
