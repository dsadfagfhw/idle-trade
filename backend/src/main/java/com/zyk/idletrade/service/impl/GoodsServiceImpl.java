package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.dto.GoodsCreateRequest;
import com.zyk.idletrade.entity.Goods;
import com.zyk.idletrade.mapper.GoodsMapper;
import com.zyk.idletrade.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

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
        Goods goods = getById(id);
        if (goods == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        baseMapper.increaseViewCount(id);
        goods.setViewCount(goods.getViewCount() == null ? 1 : goods.getViewCount() + 1);
        return goods;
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
    }
}
