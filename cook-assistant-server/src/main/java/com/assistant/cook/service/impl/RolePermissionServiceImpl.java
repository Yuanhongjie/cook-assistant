package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.entity.RolePermissionDO;
import com.assistant.cook.mapper.RolePermissionMapper;
import com.assistant.cook.service.RolePermissionService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 角色-权限授予服务实现。
 *
 * <p>RolePermissionDO 经 CreateBaseDO 继承 BaseDO,走 BaseServiceImpl 获得 Mapper 注入。</p>
 */
@Service
public class RolePermissionServiceImpl extends BaseServiceImpl<RolePermissionMapper, RolePermissionDO>
        implements RolePermissionService {

    @Override
    public List<Long> listPermissionIdsByRoleIds(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return List.of();
        }
        return baseMapper.selectList(Wrappers.<RolePermissionDO>lambdaQuery()
                        .in(RolePermissionDO::getRoleId, roleIds))
                .stream().map(RolePermissionDO::getPermissionId).distinct().toList();
    }
}
