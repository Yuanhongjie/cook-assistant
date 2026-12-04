package com.assistant.cook.service;

import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.UserErrorCode;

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

    /**
     * @description 切换激活身份:校验目标身份归属与启用状态后重签 token(claim: userId + targetIdentityId);
     * 契约与登录一致只签发 token,新身份信息与权限点由 GET /user/info 按需提供
     * @param userId 当前登录用户 id,来自 token 解析
     * @param targetIdentityId 目标身份 id
     * @return 新签发的 token(契约与登录一致)
     * @throws BusinessException 错误码为 {@link UserErrorCode#IDENTITY_SWITCH_INVALID}:
     *         目标身份不存在、不属于本人或已禁用
     */
    LoginRespDTO switchIdentity(long userId, Long targetIdentityId);
}
