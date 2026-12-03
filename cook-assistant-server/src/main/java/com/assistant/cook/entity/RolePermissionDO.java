package com.assistant.cook.entity;

import com.assistant.cook.common.entity.CreateBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色-权限授予表实体,对应 role_permission 表;只记录授予、无更新与逻辑删除语义,
 * 继承 CreateBaseDO(仅补 role_id/permission_id 业务列)。
 */
@TableName("role_permission")
@Getter
@Setter
public class RolePermissionDO extends CreateBaseDO {

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;

    /** 权限点 permission.id(逻辑关联,无外键) */
    private Long permissionId;
}
