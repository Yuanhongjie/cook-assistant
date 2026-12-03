package com.assistant.cook.service;

import java.util.Set;

/**
 * 权限服务:按激活身份聚合有效权限点,收敛身份-角色-权限链路的关联查询。
 */
public interface PermissionService {

    /**
     * @description 取身份的权限点 code 全量:所挂启用角色的权限并集
     * @param identityId 激活身份 id
     * @return 权限点 code 集合;身份未绑角色或入参为 null 时为空集合
     */
    Set<String> listPermissionCodes(Long identityId);
}
