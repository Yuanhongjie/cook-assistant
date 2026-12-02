package com.assistant.cook.service;

import java.util.List;

/**
 * 用户-角色关联服务:user_role 单表读写,收敛对 UserRoleMapper 的直接访问。
 */
public interface UserRoleService {

    /**
     * @description 给用户绑定一个角色
     */
    void bindRole(Long userId, Long roleId);

    /**
     * @description 查用户已绑定的全部角色 id
     */
    List<Long> listRoleIds(Long userId);
}
