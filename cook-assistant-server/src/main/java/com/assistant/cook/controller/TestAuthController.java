package com.assistant.cook.controller;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.result.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 鉴权链路验证接口(临时):
 * /test/auth/token 模拟登录签发 token(白名单放行,任何人可签,登录上线后必须删除);
 * /test/auth/whoami 不在白名单,演示拦截器 401 与 token 放行。
 * 两个接口均于登录接口上线后随白名单条目一并移除。
 */
@RestController
public class TestAuthController {

    private final JwtTokenProvider jwtTokenProvider;

    public TestAuthController(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /** 测试用 token 签发,模拟未来 AuthController 登录接口的返回 */
    @GetMapping("/test/auth/token")
    public ApiResponse<Map<String, Object>> token(@RequestParam(defaultValue = "123") long userId,
                                                  @RequestParam(required = false) Long activeRoleId) {
        Map<String, Object> data = new HashMap<>();
        data.put("token", jwtTokenProvider.createToken(userId, activeRoleId));
        data.put("userId", userId);
        data.put("activeRoleId", activeRoleId);
        return ApiResponse.ok(data);
    }

    @GetMapping("/test/auth/whoami")
    public ApiResponse<Map<String, Object>> whoami() {
        UserContext.LoginUser user = UserContext.get();
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.userId());
        data.put("activeRoleId", user.activeRoleId());
        return ApiResponse.ok(data);
    }
}
