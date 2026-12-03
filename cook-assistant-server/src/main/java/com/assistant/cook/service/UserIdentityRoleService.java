package com.assistant.cook.service;

import java.util.List;

/**
 * 身份-角色授予服务:user_identity_role 单表读写,收敛对 UserIdentityRoleMapper 的直接访问。
 */
public interface UserIdentityRoleService {

    /**
     * @description 建立身份与角色的授予关系
     * @param identityId 身份 user_identity.id
     * @param roleId     角色 role.id
     * @param createBy   授予人 user.id;注册模板生成时为身份归属用户本人
     */
    void bind(Long identityId, Long roleId, Long createBy);

    /**
     * @description 查身份授予的全部角色 id
     * @return 角色 id 列表;未授予任何角色时为空列表
     */
    List<Long> listRoleIds(Long identityId);
}
