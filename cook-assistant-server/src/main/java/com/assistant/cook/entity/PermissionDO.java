package com.assistant.cook.entity;

import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限点表实体,对应 permission 表;代码同步的字典数据,仅 id 与业务字段,继承 BaseDO。
 */
@TableName("permission")
@Getter
@Setter
public class PermissionDO extends BaseDO {

    /** 权限点编码,如 page:recipe:browse */
    private String code;

    /** 权限点名 */
    private String name;

    /** 类型:1=页面,2=按钮;按钮必挂页面,页面 parent_id 恒空 */
    private Integer type;

    /** 父权限点 id */
    private Long parentId;

    /** 排序值,小者在前 */
    private Integer sort;
}
