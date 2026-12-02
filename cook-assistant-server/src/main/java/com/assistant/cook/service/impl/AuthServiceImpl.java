package com.assistant.cook.service.impl;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.common.wechat.WechatApiClient;
import com.assistant.cook.common.wechat.WechatApiClient.WxSession;
import com.assistant.cook.common.wechat.WechatProperties;
import com.assistant.cook.dto.user.login.LoginRespDTO;
import com.assistant.cook.dto.user.login.LoginRespDTO.RoleView;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.entity.UserWechatDO;
import com.assistant.cook.service.AuthService;
import com.assistant.cook.service.RoleService;
import com.assistant.cook.service.UserRoleService;
import com.assistant.cook.service.UserService;
import com.assistant.cook.service.UserWechatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 账号认证服务实现:微信登录的核心链路。
 * 单表读写统一收敛到各领域 Service,本类只负责登录流程编排。
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    /** 新用户默认角色:普通用户,初始数据固定 id=1 */
    private static final long DEFAULT_ROLE_ID = 1L;

    private final WechatApiClient wechatApiClient;
    private final WechatProperties wechatProperties;
    private final UserService userService;
    private final UserWechatService userWechatService;
    private final UserRoleService userRoleService;
    private final RoleService roleService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(WechatApiClient wechatApiClient, WechatProperties wechatProperties,
                           UserService userService, UserWechatService userWechatService,
                           UserRoleService userRoleService, RoleService roleService,
                           JwtTokenProvider jwtTokenProvider) {
        this.wechatApiClient = wechatApiClient;
        this.wechatProperties = wechatProperties;
        this.userService = userService;
        this.userWechatService = userWechatService;
        this.userRoleService = userRoleService;
        this.roleService = roleService;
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
        if (user.getStatus() != null && user.getStatus() == CommonStatusConstants.DISABLED) {
            throw new BusinessException(UserErrorCode.USER_DISABLED);
        }
        List<RoleView> roles = loadRoles(user.getId());
        Long activeRoleId = roles.isEmpty() ? null : roles.get(0).id();
        userService.touchLastLoginTime(user.getId());
        String token = jwtTokenProvider.createToken(user.getId(), activeRoleId);
        return new LoginRespDTO(token, user.getId(), user.getNickname(), user.getAvatarUrl(), activeRoleId, roles);
    }

    /**
     * 按 (appid, openid) 查绑定:已有则取对应用户,没有则注册新用户并绑定默认角色。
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
            userRoleService.bindRole(user.getId(), DEFAULT_ROLE_ID);
            return user;
        }
        // 并发首登同一 openid 撞唯一键:改用并发方创建的账户
        return userService.findById(effective.getUserId());
    }

    /** 查用户全部角色,按 sort 升序;首个角色作为登录后的默认激活角色 */
    private List<RoleView> loadRoles(Long userId) {
        List<Long> roleIds = userRoleService.listRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return roleService.listByIdsOrdered(roleIds)
                .stream()
                .map(r -> new RoleView(r.getId(), r.getCode(), r.getName()))
                .toList();
    }
}
