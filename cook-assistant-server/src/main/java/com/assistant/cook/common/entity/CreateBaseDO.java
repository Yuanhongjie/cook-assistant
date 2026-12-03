package com.assistant.cook.common.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 创建信息基类:在 {@link BaseDO}(仅 id)之上增加创建审计字段
 * (create_time/create_by),无更新与逻辑删除语义。
 *
 * <p>适用:只记录创建、行不再更新的表(纯关联表、日志类表)。
 * create_time 由数据库 DEFAULT CURRENT_TIMESTAMP 维护,应用层不做自动填充;
 * create_by 由业务层手动赋值,取值语义由业务场景定义(不限定为用户 id),
 * 系统初始化 / 自助创建等无操作者上下文场景可空。
 * 需要更新审计与逻辑删除的表继承 {@link AuditBaseDO}。</p>
 */
@Getter
@Setter
public abstract class CreateBaseDO extends BaseDO {

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 创建操作者标识;语义由业务场景定义,无操作者上下文的场景为 null */
    private Long createBy;
}
