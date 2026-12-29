package com.zyk.idletrade.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户公开主页信息（不含密码/手机号等隐私字段）
 */
@Data
@Builder
public class UserProfile {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private LocalDateTime createTime;
    private long goodsCount;
}
