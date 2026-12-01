package com.assistant.cook.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求体。
 *
 * @param code 小程序端 wx.login() 获得的临时凭证
 */
public record LoginRequest(@NotBlank(message = "code 不能为空") String code) {
}
