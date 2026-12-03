package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户-角色关联表实体,对应 user_role 表。
 *
 * <p>纯关联表(物理删除):解绑无审计价值,无 is_deleted/update_time 字段,
 * 故不继承 {@link com.assistant.cook.common.entity.BaseDO},避免
 * {@code @TableLogic} 逻辑删除条件作用在不存在的列上。</p>
 */
@TableName("user_role")
@Getter
@Setter
public class UserRoleDO {

    /** 主键,数据库自增 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户 user.id(逻辑关联,无外键) */
    private Long userId;

    /** 角色 role.id(逻辑关联,无外键) */
    private Long roleId;

    /** 创建时间 */
    private LocalDateTime createTime;
}
