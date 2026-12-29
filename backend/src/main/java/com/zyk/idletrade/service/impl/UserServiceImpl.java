package com.zyk.idletrade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zyk.idletrade.common.exception.BusinessException;
import com.zyk.idletrade.common.result.ResultCode;
import com.zyk.idletrade.dto.LoginRequest;
import com.zyk.idletrade.dto.LoginResponse;
import com.zyk.idletrade.dto.RegisterRequest;
import com.zyk.idletrade.entity.User;
import com.zyk.idletrade.mapper.UserMapper;
import com.zyk.idletrade.security.JwtUtil;
import com.zyk.idletrade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse register(RegisterRequest request) {
        boolean exists = lambdaQuery().eq(User::getUsername, request.getUsername()).exists();
        if (exists) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setStatus(1);
        save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return LoginResponse.of(user, token);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = lambdaQuery().eq(User::getUsername, request.getUsername()).one();
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return LoginResponse.of(user, token);
    }

    @Override
    public User getByIdOrThrow(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return user;
    }
}
