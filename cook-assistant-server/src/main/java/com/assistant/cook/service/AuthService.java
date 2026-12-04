package com.assistant.cook.service;

import com.assistant.cook.dto.user.login.LoginRespDTO;

/**
 * 账号认证服务。
 */
public interface AuthService {

    /**
     * @description 微信登录:code 换 openid,老用户直接登录,新用户自动注册并按模板复制默认身份
     * @param code 小程序端 wx.login() 获得的临时凭证
     * @return 登录响应(仅 token;claims: userId + activeIdentityId)
     */
    LoginRespDTO loginByWechat(String code);
}
