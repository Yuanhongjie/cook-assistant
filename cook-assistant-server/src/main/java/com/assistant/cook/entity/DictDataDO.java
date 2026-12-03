package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.AuditBaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典数据表(dict_data):字典类型下的具体选项项,parent_id 多级树形。
 */
@TableName("dict_data")
@Getter
@Setter
public class DictDataDO extends AuditBaseDO {

    /** 所属字典类型 id */
    private Long dictTypeId;

    /** 父级字典项 id,0=根节点 */
    private Long parentId;

    /** 项编码,类型内全树唯一 */
    private String code;

    /** 项名称 */
    private String name;

    /** 排序值,同层内小者在前 */
    private Integer sort;

    /** 备注 */
    private String remark;

    /** 状态:0=停用,1=启用 */
    private Integer status;
}
