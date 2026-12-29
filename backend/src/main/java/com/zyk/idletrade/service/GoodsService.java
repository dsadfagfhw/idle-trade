package com.zyk.idletrade.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zyk.idletrade.dto.GoodsCreateRequest;
import com.zyk.idletrade.entity.Goods;

public interface GoodsService extends IService<Goods> {

    Goods createGoods(Long userId, GoodsCreateRequest request);

    Page<Goods> pageGoods(int pageNum, int pageSize, String keyword, Long categoryId);

    Goods getDetail(Long id);

    Page<Goods> pageMyGoods(Long userId, int pageNum, int pageSize);

    Page<Goods> pageUserOnSale(Long userId, int pageNum, int pageSize);

    long countOnSaleByUser(Long userId);

    void deleteGoods(Long userId, Long goodsId);

    /** 清除商品详情缓存（商品状态变更 / 删除时调用） */
    void evictDetailCache(Long goodsId);
}
