package com.assistant.cook.service.impl;

import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.CommonErrorCode;
import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.dto.user.info.UserInfoRespDTO;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.entity.UserIdentityDO;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.mapper.UserMapper;
import com.assistant.cook.service.PermissionService;
import com.assistant.cook.service.UserIdentityService;
import com.assistant.cook.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 用户服务实现。
 *
 * <p>UserDO 经 CreateBaseDO 继承 BaseDO,走 BaseService 获得 Mapper 注入;
 * 用户信息聚合跨身份/权限域,只注入对应领域 Service,不触碰其 Mapper。</p>
 */
@Slf4j
@Service
public class UserServiceImpl extends BaseService<UserMapper, UserDO> implements UserService {

    private final UserIdentityService userIdentityService;
    private final PermissionService permissionService;

    public UserServiceImpl(UserIdentityService userIdentityService, PermissionService permissionService) {
        this.userIdentityService = userIdentityService;
        this.permissionService = permissionService;
    }

    @Override
    public UserDO findById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<UserDO> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return mapper.selectList(new LambdaQueryWrapper<UserDO>().in(UserDO::getId, ids));
    }

    @Override
    public UserDO createWechatDefaultUser() {
        UserDO user = new UserDO();
        user.setStatus(CommonStatusConstants.ENABLED);
        mapper.insert(user);
        return user;
    }

    @Override
    public void touchLastLoginTime(Long userId) {
        UserDO update = new UserDO();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        mapper.updateById(update);
    }

    @Override
    public UserInfoRespDTO getUserInfo(long userId, Long activeIdentityId) {
        List<UserIdentityDO> identities = userIdentityService.listEnabledByUserId(userId);
        if (identities.isEmpty()) {
            log.warn("用户无启用身份,无法聚合用户信息, userId={}", userId);
            throw new BusinessException(UserErrorCode.IDENTITY_MISSING);
        }
        // token 中的激活身份必须仍处于启用状态,否则拒绝服务:
        // token claim 是激活身份的唯一事实来源,静默回退默认身份会造成"本次响应的身份
        // 与后续按 token 鉴权的身份不一致",且掩盖身份被禁用的异常状态;
        // 抛 401 交给前端单飞重登——重登会以默认身份重签 token,状态自然收敛
        UserIdentityDO active = identities.stream()
                .filter(it -> it.getId().equals(activeIdentityId))
                .findFirst()
                .orElse(null);
        if (active == null) {
            log.info("token 激活身份不存在或已禁用,要求重新登录, userId={}, tokenIdentityId={}", userId, activeIdentityId);
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }

        Set<String> permissions = permissionService.listPermissionCodes(active.getId());
        List<UserInfoRespDTO.IdentityView> views = identities.stream()
                .map(it -> new UserInfoRespDTO.IdentityView(it.getId(), it.getNickname(), it.getAvatarFileId()))
                .toList();
        UserInfoRespDTO.IdentityView activeView =
                new UserInfoRespDTO.IdentityView(active.getId(), active.getNickname(), active.getAvatarFileId());
        return new UserInfoRespDTO(userId, activeView, views, permissions);
    }
}
