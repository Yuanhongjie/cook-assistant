package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.AuditBaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 字典类型表(dict_type):一类字典选项的元信息。
 */
@TableName("dict_type")
@Getter
@Setter
public class DictTypeDO extends AuditBaseDO {

    /** 类型编码,全局唯一 */
    private String code;

    /** 类型名称 */
    private String name;

    /** 备注 */
    private String remark;

    /** 状态:0=停用,1=启用 */
    private Integer status;
}
