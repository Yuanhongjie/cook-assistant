package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.BaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典类型表实体(dict_type):一类字典选项的元信息,如"食材单位"。
 * 状态取值:0=停用,1=启用。
 */
@TableName("dict_type")
@Getter
@Setter
public class DictTypeDO extends BaseDO {

    /** 类型编码,全局唯一,如 ingredient_unit */
    private String code;

    /** 类型名称,如"食材单位" */
    private String name;

    /** 备注 */
    private String remark;

    /** 状态:0=停用,1=启用 */
    private Integer status;
}
