package com.zyk.idletrade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zyk.idletrade.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
