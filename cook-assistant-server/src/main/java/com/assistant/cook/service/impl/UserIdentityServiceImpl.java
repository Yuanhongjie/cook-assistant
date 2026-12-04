package com.assistant.cook.service.impl;

import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.CommonErrorCode;
import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.dto.user.identity.UserIdentityInfoRespDTO;
import com.assistant.cook.dto.user.identity.UserIdentityListRespDTO;
import com.assistant.cook.dto.user.identity.UserIdentityViewDTO;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.entity.UserIdentityDO;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.mapper.UserIdentityMapper;
import com.assistant.cook.service.PermissionService;
import com.assistant.cook.service.RoleService;
import com.assistant.cook.service.UserIdentityRoleService;
import com.assistant.cook.service.UserIdentityService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户身份服务实现。
 *
 * <p>UserIdentityDO 继承 BaseDO(有 is_deleted),走 BaseService;
 * 身份-角色授予关系由 {@link UserIdentityRoleService} 承载,本类只做编排,不直接触碰其 Mapper;
 * 当前身份信息聚合跨权限域,只注入 PermissionService 领域 Service。</p>
 */
@Slf4j
@Service
public class UserIdentityServiceImpl extends BaseService<UserIdentityMapper, UserIdentityDO>
        implements UserIdentityService {

    /** 微信注册默认身份昵称,后续用户可在身份管理中自行修改 */
    private static final String DEFAULT_IDENTITY_NICKNAME = "微信用户";

    /** 注册默认绑定的角色编码:基础浏览,初始数据固定 */
    private static final String DEFAULT_ROLE_CODE = "recipe:browse";

    private final UserIdentityRoleService userIdentityRoleService;
    private final RoleService roleService;
    private final PermissionService permissionService;

    public UserIdentityServiceImpl(UserIdentityRoleService userIdentityRoleService, RoleService roleService,
                                   PermissionService permissionService) {
        this.userIdentityRoleService = userIdentityRoleService;
        this.roleService = roleService;
        this.permissionService = permissionService;
    }

    @Override
    public UserIdentityDO createDefaultIdentity(long userId) {
        RoleDO role = roleService.findByCode(DEFAULT_ROLE_CODE);
        if (role == null) {
            log.error("数据异常: 默认角色不存在, code={}, userId={}", DEFAULT_ROLE_CODE, userId);
            throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
        }
        UserIdentityDO identity = new UserIdentityDO();
        identity.setUserId(userId);
        identity.setNickname(DEFAULT_IDENTITY_NICKNAME);
        identity.setStatus(CommonStatusConstants.ENABLED);
        identity.setCreateBy(userId);
        mapper.insert(identity);

        userIdentityRoleService.bind(identity.getId(), role.getId(), userId);
        return identity;
    }

    @Override
    public List<UserIdentityDO> listEnabledByUserId(Long userId) {
        return mapper.selectList(Wrappers.<UserIdentityDO>lambdaQuery()
                .eq(UserIdentityDO::getUserId, userId)
                .eq(UserIdentityDO::getStatus, CommonStatusConstants.ENABLED)
                .orderByAsc(UserIdentityDO::getId));
    }

    @Override
    public Map<Long, String> mapNicknameByUserIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        // 按 id 升序即按创建先后,每用户首个启用身份即其默认身份
        List<UserIdentityDO> identities = mapper.selectList(Wrappers.<UserIdentityDO>lambdaQuery()
                .in(UserIdentityDO::getUserId, userIds)
                .eq(UserIdentityDO::getStatus, CommonStatusConstants.ENABLED)
                .orderByAsc(UserIdentityDO::getId));
        Map<Long, String> nicknames = new LinkedHashMap<>();
        for (UserIdentityDO identity : identities) {
            nicknames.putIfAbsent(identity.getUserId(), identity.getNickname());
        }
        return nicknames;
    }

    @Override
    public String nicknameOf(Long userId) {
        if (userId == null) {
            return null;
        }
        return mapNicknameByUserIds(List.of(userId)).get(userId);
    }

    @Override
    public UserIdentityInfoRespDTO getActiveIdentityInfo(long userId, Long activeIdentityId) {
        List<UserIdentityDO> identities = requireEnabledIdentities(userId);
        UserIdentityDO active = requireActiveIdentity(userId, activeIdentityId, identities);
        Set<String> permissions = permissionService.listPermissionCodes(active.getId());
        return new UserIdentityInfoRespDTO(userId, active.getId(), active.getNickname(), active.getAvatarFileId(),
                identities.size() > 1, permissions);
    }

    @Override
    public UserIdentityListRespDTO listUserIdentities(long userId, Long activeIdentityId) {
        List<UserIdentityDO> identities = requireEnabledIdentities(userId);
        UserIdentityDO active = requireActiveIdentity(userId, activeIdentityId, identities);
        List<UserIdentityViewDTO> views = identities.stream()
                .map(it -> new UserIdentityViewDTO(it.getId(), it.getNickname(), it.getAvatarFileId()))
                .toList();
        return new UserIdentityListRespDTO(active.getId(), views);
    }

    /** 查启用身份并断言非空:正常注册流程必有默认身份,出现即数据异常 */
    private List<UserIdentityDO> requireEnabledIdentities(long userId) {
        List<UserIdentityDO> identities = listEnabledByUserId(userId);
        if (identities.isEmpty()) {
            log.warn("用户无启用身份,无法聚合身份信息, userId={}", userId);
            throw new BusinessException(UserErrorCode.IDENTITY_MISSING);
        }
        return identities;
    }

    /**
     * 断言 token 中的激活身份仍处于启用状态,返回该身份:
     * token claim 是激活身份的唯一事实来源,回退别的身份会造成展示身份与后续按 token 鉴权的身份不一致;
     * 抛 401 交给前端单飞重登——重登会以默认身份重签 token,状态自然收敛
     */
    private UserIdentityDO requireActiveIdentity(long userId, Long activeIdentityId, List<UserIdentityDO> identities) {
        UserIdentityDO active = identities.stream()
                .filter(it -> it.getId().equals(activeIdentityId))
                .findFirst()
                .orElse(null);
        if (active == null) {
            log.info("token 激活身份不存在或已禁用,要求重新登录, userId={}, tokenIdentityId={}", userId, activeIdentityId);
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
        return active;
    }
}
