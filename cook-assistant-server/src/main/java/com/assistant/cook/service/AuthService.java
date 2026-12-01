package com.assistant.cook.service;

import com.assistant.cook.dto.user.login.LoginRespDTO;

/**
 * 账号认证服务。
 */
public interface AuthService {

    /**
     * @description 微信登录:code 换 openid,老用户直接登录,新用户自动注册并绑定默认角色
     * @param code 小程序端 wx.login() 获得的临时凭证
     * @return token 与用户信息
     */
    LoginRespDTO loginByWechat(String code);
}
