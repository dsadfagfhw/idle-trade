package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.entity.Favorite;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.mapper.FavoriteMapper;
import com.zyk.idletrade.mapper.GoodsMapper;
import com.zyk.idletrade.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final GoodsMapper goodsMapper;

    @Override
    public void addFavorite(Long userId, Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (isFavorite(userId, goodsId)) {
            return; // 幂等：已收藏则忽略
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setGoodsId(goodsId);
        save(favorite);
    }

    @Override
    public void removeFavorite(Long userId, Long goodsId) {
        remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getGoodsId, goodsId));
    }

    @Override
    public boolean isFavorite(Long userId, Long goodsId) {
        return count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getGoodsId, goodsId)) > 0;
    }

    @Override
    public Page<Goods> pageMyFavorites(Long userId, int pageNum, int pageSize) {
        Page<Favorite> favPage = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));

        List<Long> ids = favPage.getRecords().stream().map(Favorite::getGoodsId).toList();
        if (ids.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        List<Goods> goodsList = goodsMapper.selectBatchIds(ids);
        Map<Long, Goods> map = goodsList.stream()
                .collect(Collectors.toMap(Goods::getId, g -> g));
        // 按收藏时间倒序输出
        List<Goods> ordered = ids.stream().map(map::get).filter(Objects::nonNull).toList();

        Page<Goods> result = new Page<>(pageNum, pageSize, favPage.getTotal());
        result.setRecords(ordered);
        return result;
    }
}
