package com.assistant.cook.controller.user;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.user.login.LoginReqDTO;
import com.assistant.cook.dto.user.login.LoginRespDTO;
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

    /**
     * @description 微信登录:wx.login() 的 code 换 token 与用户信息
     * @return data=token、用户信息与角色列表
     */
    @PostMapping("/login")
    public ApiResponse<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO request) {
        return ApiResponse.ok(authService.loginByWechat(request.code()));
    }
}
