package com.zyk.idletrade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发送消息请求
 */
@Data
public class MessageSendRequest {

    @NotNull(message = "接收者不能为空")
    private Long receiverId;

    @NotNull(message = "关联商品不能为空")
    private Long goodsId;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 2000, message = "消息最长 2000 字")
    private String content;
}
