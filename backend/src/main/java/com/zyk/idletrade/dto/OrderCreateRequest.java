package com.zyk.idletrade.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 下单请求
 */
@Data
public class OrderCreateRequest {

    @NotNull(message = "请选择商品")
    private Long goodsId;

    @Size(max = 500, message = "留言最长 500 字")
    private String remark;
}
