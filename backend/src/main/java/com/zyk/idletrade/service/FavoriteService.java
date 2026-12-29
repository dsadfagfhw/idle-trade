package com.zyk.idletrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zyk.idletrade.entity.Favorite;
import com.zyk.idletrade.entity.Goods;

public interface FavoriteService extends IService<Favorite> {

    void addFavorite(Long userId, Long goodsId);

    void removeFavorite(Long userId, Long goodsId);

    boolean isFavorite(Long userId, Long goodsId);

    Page<Goods> pageMyFavorites(Long userId, int pageNum, int pageSize);
}
