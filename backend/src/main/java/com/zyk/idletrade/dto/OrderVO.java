package com.zyk.idletrade.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单展示 VO（含商品标题/图片快照）
 */
@Data
@Builder
public class OrderVO {

    private Long id;
    private String orderNo;
    private Long goodsId;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal price;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private String goodsTitle;
    private String goodsImage;
}
