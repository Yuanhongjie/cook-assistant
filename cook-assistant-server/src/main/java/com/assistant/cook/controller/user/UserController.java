package com.assistant.cook.controller.user;

import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.user.info.UserIdentityInfoRespDTO;
import com.assistant.cook.service.UserIdentityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@Tag(name = "用户", description = "登录用户个人信息;/user/** 受登录拦截,需携带 token")
public class UserController {

    private final UserIdentityService userIdentityService;

    public UserController(UserIdentityService userIdentityService) {
        this.userIdentityService = userIdentityService;
    }

    @Operation(summary = "当前身份信息",
            description = "从 token 解析 userId 与激活身份,返回激活身份(昵称/头像文件 id)与权限点全量;头像按文件约定只回传文件 id,前端走下载端点加载;身份列表不在本接口返回,切换身份时另行获取")
    @GetMapping("/info")
    public ApiResponse<UserIdentityInfoRespDTO> info() {
        long userId = UserContext.requireUserId();
        return ApiResponse.ok(userIdentityService.getActiveIdentityInfo(userId, UserContext.currentActiveIdentityId()));
    }
}
