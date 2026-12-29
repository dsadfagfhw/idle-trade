package com.zyk.idletrade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zyk.idletrade.dto.LoginRequest;
import com.zyk.idletrade.dto.LoginResponse;
import com.zyk.idletrade.dto.RegisterRequest;
import com.zyk.idletrade.entity.User;

public interface UserService extends IService<User> {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    User getByIdOrThrow(Long id);
}
