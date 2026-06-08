package com.english.learning.controller;

import com.english.learning.common.Result;
import com.english.learning.dto.LoginRequest;
import com.english.learning.dto.LoginResponse;
import com.english.learning.dto.RegisterRequest;
import com.english.learning.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success("登录成功", response);
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return Result.success("注册成功", null);
    }

    /**
     * 退出登录（JWT 无状态，实际由前端清除 token；此接口仅保证调用不 404）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success(null);
    }
}
