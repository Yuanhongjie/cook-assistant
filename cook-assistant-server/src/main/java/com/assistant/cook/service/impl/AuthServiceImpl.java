package com.assistant.cook.service.impl;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.UserErrorCode;
import com.assistant.cook.common.wechat.WechatApiClient;
import com.assistant.cook.common.wechat.WechatApiClient.WxSession;
import com.assistant.cook.common.wechat.WechatProperties;
import com.assistant.cook.dto.LoginResponse;
import com.assistant.cook.dto.LoginResponse.RoleView;
import com.assistant.cook.service.AuthService;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.entity.UserRoleDO;
import com.assistant.cook.entity.UserWechatDO;
import com.assistant.cook.mapper.RoleMapper;
import com.assistant.cook.mapper.UserMapper;
import com.assistant.cook.mapper.UserRoleMapper;
import com.assistant.cook.mapper.UserWechatMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 账号认证服务实现:微信登录的核心链路。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    /** 新用户默认角色:普通用户,见 sql/v1/05-data-init-role.sql(id=1 user) */
    private static final long DEFAULT_ROLE_ID = 1L;

    /** 微信注册用户的默认昵称,后续用户可在"我的"页自行修改 */
    private static final String DEFAULT_NICKNAME = "微信用户";

    private final WechatApiClient wechatApiClient;
    private final WechatProperties wechatProperties;
    private final UserMapper userMapper;
    private final UserWechatMapper userWechatMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(WechatApiClient wechatApiClient, WechatProperties wechatProperties,
                           UserMapper userMapper, UserWechatMapper userWechatMapper,
                           UserRoleMapper userRoleMapper, RoleMapper roleMapper,
                           JwtTokenProvider jwtTokenProvider) {
        this.wechatApiClient = wechatApiClient;
        this.wechatProperties = wechatProperties;
        this.userMapper = userMapper;
        this.userWechatMapper = userWechatMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse loginByWechat(String code) {
        if (wechatProperties.secret() == null || wechatProperties.secret().isBlank()) {
            throw new BusinessException(UserErrorCode.WECHAT_CONFIG_MISSING);
        }
        WxSession session = wechatApiClient.code2Session(code);
        UserDO user = findOrCreateUser(session);
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(UserErrorCode.USER_DISABLED);
        }
        List<RoleView> roles = loadRoles(user.getId());
        Long activeRoleId = roles.isEmpty() ? null : roles.get(0).id();
        touchLastLoginTime(user.getId());
        String token = jwtTokenProvider.createToken(user.getId(), activeRoleId);
        return new LoginResponse(token, user.getId(), user.getNickname(), user.getAvatarUrl(), activeRoleId, roles);
    }

    /**
     * 按 (appid, openid) 查绑定:已有则取对应用户,没有则注册新用户并绑定默认角色。
     */
    private UserDO findOrCreateUser(WxSession session) {
        String appid = wechatProperties.appid();
        UserWechatDO binding = userWechatMapper.selectOne(Wrappers.<UserWechatDO>lambdaQuery()
                .eq(UserWechatDO::getAppid, appid)
                .eq(UserWechatDO::getOpenid, session.openid()));
        if (binding != null) {
            UserDO user = userMapper.selectById(binding.getUserId());
            if (user == null) {
                log.error("数据异常: 微信绑定存在但用户不存在, bindingId={}, userId={}", binding.getId(), binding.getUserId());
                throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
            }
            return user;
        }
        UserDO user = new UserDO();
        user.setNickname(DEFAULT_NICKNAME);
        user.setStatus(0);
        userMapper.insert(user);

        UserWechatDO newBinding = new UserWechatDO();
        newBinding.setUserId(user.getId());
        newBinding.setAppid(appid);
        newBinding.setOpenid(session.openid());
        newBinding.setUnionid(session.unionid());
        try {
            userWechatMapper.insert(newBinding);
        } catch (DuplicateKeyException e) {
            // 并发首登同一 openid 撞 (appid, openid) 唯一键:放弃本次插入,改用并发方创建的账户
            log.warn("微信绑定并发注册冲突,回查已有绑定: openid={}", session.openid());
            UserWechatDO exist = userWechatMapper.selectOne(Wrappers.<UserWechatDO>lambdaQuery()
                    .eq(UserWechatDO::getAppid, appid)
                    .eq(UserWechatDO::getOpenid, session.openid()));
            if (exist == null) {
                throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
            }
            return userMapper.selectById(exist.getUserId());
        }

        UserRoleDO userRole = new UserRoleDO();
        userRole.setUserId(user.getId());
        userRole.setRoleId(DEFAULT_ROLE_ID);
        userRoleMapper.insert(userRole);
        return user;
    }

    /** 查用户全部角色,按 sort 升序;首个角色作为登录后的默认激活角色 */
    private List<RoleView> loadRoles(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(Wrappers.<UserRoleDO>lambdaQuery()
                        .eq(UserRoleDO::getUserId, userId))
                .stream().map(UserRoleDO::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return roleMapper.selectList(Wrappers.<RoleDO>lambdaQuery()
                        .in(RoleDO::getId, roleIds)
                        .orderByAsc(RoleDO::getSort))
                .stream()
                .map(r -> new RoleView(r.getId(), r.getCode(), r.getName()))
                .toList();
    }

    private void touchLastLoginTime(Long userId) {
        UserDO update = new UserDO();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(update);
    }
}
