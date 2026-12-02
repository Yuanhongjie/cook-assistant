package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.entity.UserRoleDO;
import com.assistant.cook.mapper.UserRoleMapper;
import com.assistant.cook.service.UserRoleService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户-角色关联服务实现。
 */
@Service
public class UserRoleServiceImpl extends BaseService<UserRoleMapper, UserRoleDO> implements UserRoleService {

    @Override
    public void bindRole(Long userId, Long roleId) {
        UserRoleDO userRole = new UserRoleDO();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        mapper.insert(userRole);
    }

    @Override
    public List<Long> listRoleIds(Long userId) {
        return mapper.selectList(Wrappers.<UserRoleDO>lambdaQuery()
                        .eq(UserRoleDO::getUserId, userId))
                .stream().map(UserRoleDO::getRoleId).toList();
    }
}
