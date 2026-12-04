package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.entity.UserIdentityRoleDO;
import com.assistant.cook.mapper.UserIdentityRoleMapper;
import com.assistant.cook.service.UserIdentityRoleService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 身份-角色授予服务实现。
 *
 * <p>UserIdentityRoleDO 经 CreateBaseDO 继承 BaseDO,走 BaseServiceImpl 获得 Mapper 注入。</p>
 */
@Service
public class UserIdentityRoleServiceImpl extends BaseServiceImpl<UserIdentityRoleMapper, UserIdentityRoleDO>
        implements UserIdentityRoleService {

    @Override
    public void bind(Long identityId, Long roleId, Long createBy) {
        UserIdentityRoleDO bind = new UserIdentityRoleDO();
        bind.setIdentityId(identityId);
        bind.setRoleId(roleId);
        bind.setCreateBy(createBy);
        baseMapper.insert(bind);
    }

    @Override
    public List<Long> listRoleIds(Long identityId) {
        return baseMapper.selectList(Wrappers.<UserIdentityRoleDO>lambdaQuery()
                        .eq(UserIdentityRoleDO::getIdentityId, identityId))
                .stream().map(UserIdentityRoleDO::getRoleId).toList();
    }
}
