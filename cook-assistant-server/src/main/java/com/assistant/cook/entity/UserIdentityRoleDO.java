package com.assistant.cook.entity;

import com.assistant.cook.common.entity.CreateBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 身份-角色授予表实体,对应 user_identity_role 表;只记录授予、解绑即物理删除,
 * 无更新与逻辑删除语义,继承 CreateBaseDO(仅补 identity_id/role_id 业务列)。
 */
@TableName("user_identity_role")
@Getter
@Setter
public class UserIdentityRoleDO extends CreateBaseDO {

    /** 身份 user_identity.id(逻辑关联,无外键) */
    private Long identityId;

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;
}
