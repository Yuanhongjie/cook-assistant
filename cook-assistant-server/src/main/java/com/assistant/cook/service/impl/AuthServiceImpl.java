package com.assistant.cook.service.impl;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.dto.WxSession;
import com.assistant.cook.common.wechat.client.WechatApiClient;
import com.assistant.cook.common.wechat.WechatProperties;
import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.entity.UserIdentityDO;
import com.assistant.cook.entity.UserWechatDO;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.service.AuthService;
import com.assistant.cook.service.UserIdentityService;
import com.assistant.cook.service.UserService;
import com.assistant.cook.service.UserWechatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 账号认证服务实现:微信登录的核心链路。
 * 单表读写统一收敛到各领域 Service,本类只负责登录流程编排。
 *
 * <p>权限模型:身份为用户私有实例,注册时模板复制生成默认身份并绑定基础浏览角色;
 * 登录只签发 token(claims: userId + activeIdentityId),其余信息由各业务接口按需提供。</p>
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final WechatApiClient wechatApiClient;
    private final WechatProperties wechatProperties;
    private final UserService userService;
    private final UserWechatService userWechatService;
    private final UserIdentityService userIdentityService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(WechatApiClient wechatApiClient, WechatProperties wechatProperties,
                           UserService userService, UserWechatService userWechatService,
                           UserIdentityService userIdentityService, JwtTokenProvider jwtTokenProvider) {
        this.wechatApiClient = wechatApiClient;
        this.wechatProperties = wechatProperties;
        this.userService = userService;
        this.userWechatService = userWechatService;
        this.userIdentityService = userIdentityService;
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
            // 正常注册流程必有默认身份,出现即身份数据异常,与微信接口无关,不能用 WECHAT_API_ERROR 误导排障
            log.error("数据异常: 用户无可启用身份, userId={}", user.getId());
            throw new BusinessException(UserErrorCode.IDENTITY_MISSING);
        }
        UserIdentityDO activeIdentity = identities.get(0);
        userService.touchLastLoginTime(user.getId());
        return issueToken(user.getId(), activeIdentity.getId(), "登录", activeIdentity.getNickname());
    }

    @Override
    public LoginRespDTO switchIdentity(long userId, Long targetIdentityId) {
        // 防越权核心校验:目标身份必须属于本人且处于启用状态(切别人的身份 = 以别人的权限操作)
        boolean switchable = userIdentityService.listEnabledByUserId(userId).stream()
                .anyMatch(it -> it.getId().equals(targetIdentityId));
        if (!switchable) {
            log.warn("切换身份被拒:目标身份不存在、非本人或已禁用, userId={}, targetIdentityId={}",
                    userId, targetIdentityId);
            throw new BusinessException(UserErrorCode.IDENTITY_SWITCH_INVALID);
        }
        return issueToken(userId, targetIdentityId, "切换身份", null);
    }

    /**
     * 签发登录凭证:claims 携带 userId(恒定身份锚点,业务写操作直接输入)
     * 与 activeIdentityId(当前激活身份,鉴权时按它查权限;切换身份 = 重签 token)。
     * 日志不落完整 token(凭证可重放,属敏感信息),仅记录尾段摘要与长度,便于联调对账;
     * 脱敏规则单点收敛在本方法,登录与切换身份共用。
     *
     * @param scene    场景名,用于日志区分(登录 / 切换身份)
     * @param nickname 身份昵称,仅登录场景有值,切换场景传 null
     */
    private LoginRespDTO issueToken(long userId, Long identityId, String scene, String nickname) {
        String token = jwtTokenProvider.createToken(userId, identityId);
        String tokenDigest = "..." + token.substring(Math.max(0, token.length() - 8))
                + "(len=" + token.length() + ")";
        log.info("用户{}成功, userId={}, activeIdentityId={}, nickname={}, token={}",
                scene, userId, identityId, nickname, tokenDigest);
        return new LoginRespDTO(token);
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
