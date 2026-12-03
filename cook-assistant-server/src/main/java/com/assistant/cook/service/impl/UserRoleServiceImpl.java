package com.assistant.cook.service.impl;

import com.assistant.cook.entity.UserRoleDO;
import com.assistant.cook.mapper.UserRoleMapper;
import com.assistant.cook.service.UserRoleService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户-角色关联服务实现。
 *
 * <p>UserRoleDO 为纯关联表实体(物理删除,不继承 BaseDO),不继承 BaseService,
 * 直接注入 Mapper;CRUD 能力来自 UserRoleMapper 继承的 MyBatis-Plus BaseMapper。</p>
 */
@Service
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleMapper mapper;

    public UserRoleServiceImpl(UserRoleMapper mapper) {
        this.mapper = mapper;
    }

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
