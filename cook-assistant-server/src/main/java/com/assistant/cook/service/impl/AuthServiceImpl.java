package com.assistant.cook.service.impl;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.dto.WxSession;
import com.assistant.cook.common.wechat.client.WechatApiClient;
import com.assistant.cook.common.wechat.WechatProperties;
import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.dto.user.login.LoginRespDTO.IdentityView;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.entity.UserIdentityDO;
import com.assistant.cook.entity.UserWechatDO;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.service.AuthService;
import com.assistant.cook.service.PermissionService;
import com.assistant.cook.service.UserIdentityService;
import com.assistant.cook.service.UserService;
import com.assistant.cook.service.UserWechatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 账号认证服务实现:微信登录的核心链路。
 * 单表读写统一收敛到各领域 Service,本类只负责登录流程编排。
 *
 * <p>权限模型:身份为用户私有实例,注册时模板复制生成默认身份并绑定基础浏览角色;
 * 登录返回激活身份(默认身份)与权限点全量,token 携带 activeIdentityId。</p>
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final WechatApiClient wechatApiClient;
    private final WechatProperties wechatProperties;
    private final UserService userService;
    private final UserWechatService userWechatService;
    private final UserIdentityService userIdentityService;
    private final PermissionService permissionService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(WechatApiClient wechatApiClient, WechatProperties wechatProperties,
                           UserService userService, UserWechatService userWechatService,
                           UserIdentityService userIdentityService, PermissionService permissionService,
                           JwtTokenProvider jwtTokenProvider) {
        this.wechatApiClient = wechatApiClient;
        this.wechatProperties = wechatProperties;
        this.userService = userService;
        this.userWechatService = userWechatService;
        this.userIdentityService = userIdentityService;
        this.permissionService = permissionService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginRespDTO loginByWechat(String code) {
        if (wechatProperties.secret() == null || wechatProperties.secret().isBlank()) {
            throw new BusinessException(UserErrorCode.WECHAT_CONFIG_MISSING);
        }
        WxSession session = wechatApiClient.code2Session(code);
        UserDO user = findOrCreateUser(session);
        if (user.getStatus() != null && user.getStatus() != CommonStatusConstants.ENABLED) {
            throw new BusinessException(UserErrorCode.USER_DISABLED);
        }
        List<UserIdentityDO> identities = userIdentityService.listEnabledByUserId(user.getId());
        if (identities.isEmpty()) {
            log.error("数据异常: 用户无可启用身份, userId={}", user.getId());
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        UserIdentityDO activeIdentity = identities.get(0);
        userService.touchLastLoginTime(user.getId());
        String token = jwtTokenProvider.createToken(user.getId(), activeIdentity.getId());
        Set<String> permissions = permissionService.listPermissionCodes(activeIdentity.getId());
        List<IdentityView> identityViews = identities.stream()
                .map(i -> new IdentityView(i.getId(), i.getNickname(), i.getAvatarFileId()))
                .toList();
        return new LoginRespDTO(token, user.getId(), identityViews.get(0), identityViews, permissions);
    }

    /**
     * 按 (appid, openid) 查绑定:已有则取对应用户,没有则注册新用户并按模板复制默认身份。
     */
    private UserDO findOrCreateUser(WxSession session) {
        String appid = wechatProperties.appid();
        UserWechatDO binding = userWechatService.findBinding(appid, session.openid());
        if (binding != null) {
            UserDO user = userService.findById(binding.getUserId());
            if (user == null) {
                log.error("数据异常: 微信绑定存在但用户不存在, bindingId={}, userId={}", binding.getId(), binding.getUserId());
                throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
            }
            return user;
        }
        UserDO user = userService.createWechatDefaultUser();
        UserWechatDO effective = userWechatService.createBinding(user.getId(), appid, session.openid(), session.unionid());
        if (effective.getUserId().equals(user.getId())) {
            userIdentityService.createDefaultIdentity(user.getId());
            return user;
        }
        // 并发首登同一 openid 撞唯一键:改用并发方创建的账户(其身份由并发方请求的模板复制生成)
        return userService.findById(effective.getUserId());
    }
}
