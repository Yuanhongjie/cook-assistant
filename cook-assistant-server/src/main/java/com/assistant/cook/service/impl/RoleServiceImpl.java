package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.entity.RoleDO;
import com.assistant.cook.mapper.RoleMapper;
import com.assistant.cook.service.RoleService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 角色服务实现。
 *
 * <p>RoleDO 经 CreateBaseDO 继承 BaseDO,走 BaseServiceImpl 获得 Mapper 注入。</p>
 */
@Service
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, RoleDO> implements RoleService {

    @Override
    public RoleDO findByCode(String code) {
        return baseMapper.selectOne(Wrappers.<RoleDO>lambdaQuery()
                .eq(RoleDO::getCode, code));
    }

    @Override
    public List<RoleDO> listByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return baseMapper.selectBatchIds(ids);
    }
}
