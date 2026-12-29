package com.zyk.idletrade.dto;

import com.zyk.idletrade.entity.User;
import lombok.Builder;
import lombok.Data;

/**
 * 登录/注册响应
 */
@Data
@Builder
public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;

    public static LoginResponse of(User user, String token) {
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }
}
