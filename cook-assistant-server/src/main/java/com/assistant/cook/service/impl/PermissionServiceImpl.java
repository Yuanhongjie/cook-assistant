package com.assistant.cook.service.impl;

import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.entity.PermissionDO;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.mapper.PermissionMapper;
import com.assistant.cook.service.PermissionService;
import com.assistant.cook.service.RolePermissionService;
import com.assistant.cook.service.RoleService;
import com.assistant.cook.service.UserIdentityRoleService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限服务实现:v1 直查,按 身份-角色授予 → 启用角色过滤 → 角色-权限授予 → 权限点 四步关联聚合,
 * 只统计启用角色的权限;各单表读写收敛到对应领域 Service。
 *
 * <p>PermissionDO 经 BaseDO 继承,走 BaseServiceImpl 获得 permission 表 Mapper 注入;
 * 跨域读写通过各领域 Service,不注入别人的 Mapper。</p>
 */
@Service
public class PermissionServiceImpl extends BaseServiceImpl<PermissionMapper, PermissionDO> implements PermissionService {

    private final UserIdentityRoleService userIdentityRoleService;
    private final RoleService roleService;
    private final RolePermissionService rolePermissionService;

    public PermissionServiceImpl(UserIdentityRoleService userIdentityRoleService, RoleService roleService,
                                 RolePermissionService rolePermissionService) {
        this.userIdentityRoleService = userIdentityRoleService;
        this.roleService = roleService;
        this.rolePermissionService = rolePermissionService;
    }

    @Override
    public Set<String> listPermissionCodes(Long identityId) {
        if (identityId == null) {
            return Set.of();
        }
        List<Long> roleIds = userIdentityRoleService.listRoleIds(identityId);
        if (roleIds.isEmpty()) {
            return Set.of();
        }
        List<Long> enabledRoleIds = roleService.listByIds(roleIds).stream()
                .filter(r -> r.getStatus() != null && r.getStatus() == CommonStatusConstants.ENABLED)
                .map(RoleDO::getId)
                .toList();
        if (enabledRoleIds.isEmpty()) {
            return Set.of();
        }
        List<Long> permissionIds = rolePermissionService.listPermissionIdsByRoleIds(enabledRoleIds);
        return baseMapper.selectBatchIds(permissionIds).stream()
                .map(PermissionDO::getCode)
                .collect(Collectors.toUnmodifiableSet());
    }
}
