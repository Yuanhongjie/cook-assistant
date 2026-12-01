package com.assistant.cook.controller;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.LoginRequest;
import com.assistant.cook.dto.LoginResponse;
import com.assistant.cook.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号认证接口:登录相关,整体在白名单 /auth/** 内,无需 token。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 微信登录:小程序端 wx.login() 的 code 换 token 与用户信息 */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.loginByWechat(request.code()));
    }
}
