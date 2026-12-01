package com.assistant.cook.dto.user.login;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求体:code 为小程序端 wx.login() 获得的临时凭证,5 分钟有效且一次性。
 */
public record LoginReqDTO(@NotBlank(message = "code 不能为空") String code) {
}
