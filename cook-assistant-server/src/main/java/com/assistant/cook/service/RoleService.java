package com.assistant.cook.service;

import com.assistant.cook.entity.RoleDO;

import java.util.Collection;
import java.util.List;

/**
 * 角色服务:role 单表查询,收敛对 RoleMapper 的直接访问。
 */
public interface RoleService {

    /**
     * @description 按角色编码查角色
     * @param code 角色编码,冒号分层,如 recipe:browse
     * @return 命中的角色;不存在时为 null
     */
    RoleDO findByCode(String code);

    /**
     * @description 按 id 集合批量查角色
     * @return 命中的角色列表;入参为空时返回空列表
     */
    List<RoleDO> listByIds(Collection<Long> ids);
}
