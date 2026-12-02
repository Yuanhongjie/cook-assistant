package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.mapper.RoleMapper;
import com.assistant.cook.service.RoleService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 角色服务实现。
 */
@Service
public class RoleServiceImpl extends BaseService<RoleMapper, RoleDO> implements RoleService {

    @Override
    public List<RoleDO> listByIdsOrdered(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return mapper.selectList(Wrappers.<RoleDO>lambdaQuery()
                .in(RoleDO::getId, ids)
                .orderByAsc(RoleDO::getSort)
                .orderByAsc(RoleDO::getId));
    }
}
