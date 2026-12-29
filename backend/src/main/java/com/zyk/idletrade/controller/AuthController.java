package com.zyk.idletrade.controller;

import com.zyk.idletrade.common.result.Result;
import com.zyk.idletrade.dto.LoginRequest;
import com.zyk.idletrade.dto.LoginResponse;
import com.zyk.idletrade.dto.RegisterRequest;
import com.zyk.idletrade.entity.User;
import com.zyk.idletrade.security.SecurityUtil;
import com.zyk.idletrade.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.ok(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(userService.login(request));
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.ok(userService.getByIdOrThrow(SecurityUtil.getCurrentUserId()));
    }
}
