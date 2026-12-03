package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.CreateBaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户-角色关联表实体,对应 user_role 表;解绑为物理删除,无 update_time/is_deleted 字段。
 *
 * <p>纯关联表继承 {@link CreateBaseDO}(仅创建审计);create_by 记录授权操作人,
 * 由业务层手动赋值,自助注册场景可为空。</p>
 */
@TableName("user_role")
@Getter
@Setter
public class UserRoleDO extends CreateBaseDO {

    /** 用户 user.id(逻辑关联,无外键) */
    private Long userId;

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;
}
