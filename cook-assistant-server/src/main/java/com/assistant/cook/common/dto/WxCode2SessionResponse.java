package com.assistant.cook.common.dto;

/**
 * 微信 code2session 接口的原始返回结构,仅用于反序列化微信 JSON 响应。
 * 注意:微信部分接口返回 Content-Type 为 text/plain。
 *
 * @param openid      微信 openid
 * @param unionid     微信 unionid,可能为 null
 * @param sessionKey  会话密钥,本项目不使用
 * @param errcode     错误码,0=成功;微信官方"全局返回码说明"定义
 * @param errmsg      错误信息
 */
public record WxCode2SessionResponse(String openid, String unionid, String sessionKey,
                                     Integer errcode, String errmsg) {
}
