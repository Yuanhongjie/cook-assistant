package com.assistant.cook.controller.user;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.user.login.LoginReqDTO;
import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "认证", description = "微信登录;整体在白名单 /auth/** 内,无需 token")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "微信登录", description = "wx.login() 的 code 换 token(响应仅含 token;claims: userId + activeIdentityId)")
    @PostMapping("/login")
    public ApiResponse<LoginRespDTO> login(@Valid @RequestBody LoginReqDTO request) {
        return ApiResponse.ok(authService.loginByWechat(request.code()));
    }
}
