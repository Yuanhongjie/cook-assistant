package com.assistant.cook.service;

import com.assistant.cook.entity.RoleDO;

import java.util.List;

/**
 * 角色服务:role 单表查询,收敛对 RoleMapper 的直接访问。
 */
public interface RoleService {

    /**
     * @description 按 id 批量查角色,按 sort、id 升序
     */
    List<RoleDO> listByIdsOrdered(List<Long> ids);
}
