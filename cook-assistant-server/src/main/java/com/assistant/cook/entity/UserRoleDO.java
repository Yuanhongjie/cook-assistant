package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 用户-角色关联表实体,对应 user_role 表;解绑为物理删除,故无 is_deleted 字段。
 */
@TableName("user_role")
public class UserRoleDO {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户 user.id(逻辑关联,无外键) */
    private Long userId;

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;

    /** 创建时间 */
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
