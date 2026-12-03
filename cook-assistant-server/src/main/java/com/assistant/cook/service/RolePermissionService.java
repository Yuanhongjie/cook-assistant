package com.assistant.cook.service;

import java.util.Collection;
import java.util.List;

/**
 * 角色-权限授予服务:role_permission 单表读写,收敛对 RolePermissionMapper 的直接访问。
 */
public interface RolePermissionService {

    /**
     * @description 查一组角色授予的全部权限点 id(并集)
     * @param roleIds 角色 id 集合
     * @return 权限点 id 列表(已去重);无授予关系时为空列表
     */
    List<Long> listPermissionIdsByRoleIds(Collection<Long> roleIds);
}
