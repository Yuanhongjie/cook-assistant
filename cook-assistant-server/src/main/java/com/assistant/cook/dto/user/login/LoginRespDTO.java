package com.assistant.cook.dto.user.login;

/**
 * 微信登录响应:仅 token(claims: userId + activeIdentityId);其余信息由各业务接口按需提供。
 */
public record LoginRespDTO(String token) {
}
