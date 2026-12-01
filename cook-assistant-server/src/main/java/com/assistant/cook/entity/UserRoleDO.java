package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.BaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户-角色关联表实体,对应 user_role 表;解绑为物理删除,故无 is_deleted 字段。
 */
@TableName("user_role")
@Getter
@Setter
public class UserRoleDO extends BaseDO {

    /** 用户 user.id(逻辑关联,无外键) */
    private Long userId;

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;
}
