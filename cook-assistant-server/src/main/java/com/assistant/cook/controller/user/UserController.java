package com.assistant.cook.controller.user;

import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.user.identity.UserIdentityInfoRespDTO;
import com.assistant.cook.dto.user.identity.UserIdentityListRespDTO;
import com.assistant.cook.dto.user.identity.UserIdentitySwitchReqDTO;
import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.service.AuthService;
import com.assistant.cook.service.UserIdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@Tag(name = "用户", description = "登录用户个人信息;/user/** 受登录拦截,需携带 token")
public class UserController {

    private final UserIdentityService userIdentityService;
    private final AuthService authService;

    public UserController(UserIdentityService userIdentityService, AuthService authService) {
        this.userIdentityService = userIdentityService;
        this.authService = authService;
    }

    @Operation(summary = "当前身份信息",
            description = "从 token 解析 userId 与激活身份,返回激活身份(昵称/头像文件 id)与权限点全量;头像按文件约定只回传文件 id,前端走下载端点加载;身份列表不在本接口返回,切换身份时另行获取")
    @GetMapping("/info")
    public ApiResponse<UserIdentityInfoRespDTO> info() {
        long userId = UserContext.requireUserId();
        return ApiResponse.ok(userIdentityService.getActiveIdentityInfo(userId, UserContext.currentActiveIdentityId()));
    }

    @Operation(summary = "身份列表",
            description = "从 token 解析用户与激活身份,返回启用身份列表与当前激活身份 id,供切换身份页按需拉取")
    @GetMapping("/identities")
    public ApiResponse<UserIdentityListRespDTO> identities() {
        long userId = UserContext.requireUserId();
        return ApiResponse.ok(userIdentityService.listUserIdentities(userId, UserContext.currentActiveIdentityId()));
    }

    @Operation(summary = "切换身份",
            description = "校验目标身份归属与启用状态后重签 token(契约与登录一致,data 只含 token);前端存新 token 后重拉 GET /user/info 刷新身份信息与权限点")
    @PostMapping("/identities/switch")
    public ApiResponse<LoginRespDTO> switchIdentity(@Valid @RequestBody UserIdentitySwitchReqDTO request) {
        long userId = UserContext.requireUserId();
        return ApiResponse.ok(authService.switchIdentity(userId, request.targetIdentityId()));
    }
}
