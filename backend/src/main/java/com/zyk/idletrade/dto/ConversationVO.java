package com.zyk.idletrade.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话展示 VO
 */
@Data
@Builder
public class ConversationVO {

    private Long userId;          // 对方用户ID
    private String nickname;      // 对方昵称
    private String avatar;        // 对方头像
    private Long goodsId;         // 关联商品
    private String goodsTitle;
    private String goodsImage;
    private String lastMessage;   // 最后一条消息
    private LocalDateTime lastTime;
    private long unreadCount;     // 未读数
}
