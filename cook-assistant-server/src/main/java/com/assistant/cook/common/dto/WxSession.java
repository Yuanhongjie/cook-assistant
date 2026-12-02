package com.assistant.cook.common.dto;

/**
 * 微信 code2session 换取成功后的用户身份,由微信客户端返回给调用方。
 *
 * @param openid  微信 openid(按 appid 维度)
 * @param unionid 微信 unionid,可能为 null
 */
public record WxSession(String openid, String unionid) {
}
