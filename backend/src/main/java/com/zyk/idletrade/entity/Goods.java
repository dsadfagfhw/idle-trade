package com.zyk.idletrade.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品（闲置）
 */
@Data
@TableName("goods")
public class Goods {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long categoryId;

    private String title;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    /** 成色：NEW / LIKE_NEW / GOOD / FAIR / POOR（condition 是 MySQL 保留字，需加反引号转义） */
    @TableField("`condition`")
    private String condition;

    /** 图片 URL，逗号分隔 */
    private String images;

    /** 状态：0 下架，1 在售，2 已售 */
    private Integer status;

    private Integer viewCount;

    private String location;

    /** AI 生成的描述（Phase 2） */
    private String aiSummary;

    /** AI 估价报告 JSON（Phase 2） */
    private String aiValuation;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
