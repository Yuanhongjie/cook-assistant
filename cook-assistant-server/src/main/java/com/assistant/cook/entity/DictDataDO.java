package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.BaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典数据表实体(dict_data):字典类型下的具体选项项,支持 parent_id 多级树形层级。
 * 父级约定:parent_id=0 为根节点;状态取值:0=停用,1=启用。
 */
@TableName("dict_data")
@Getter
@Setter
public class DictDataDO extends BaseDO {

    /** 所属字典类型 dict_type.id(逻辑关联,无外键) */
    private Long dictTypeId;

    /** 父级字典项 dict_data.id,0=根节点 */
    private Long parentId;

    /** 项编码,类型内全树唯一,如 g */
    private String code;

    /** 项名称,如"克" */
    private String name;

    /** 排序值,同层内小者在前 */
    private Integer sort;

    /** 备注 */
    private String remark;

    /** 状态:0=停用,1=启用 */
    private Integer status;
}
