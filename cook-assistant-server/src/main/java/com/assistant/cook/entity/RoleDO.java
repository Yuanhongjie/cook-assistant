package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.AuditBaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色表实体,对应 role 表。
 */
@TableName("role")
@Getter
@Setter
public class RoleDO extends AuditBaseDO {

    /** 角色编码,如 user、admin */
    private String code;

    /** 角色名,如 普通用户 */
    private String name;

    /** 排序值,小者在前 */
    private Integer sort;

    /** 备注 */
    private String remark;
}
