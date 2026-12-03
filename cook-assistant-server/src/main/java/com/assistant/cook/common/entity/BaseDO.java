package com.assistant.cook.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;

/**
 * DO 最小基类:仅承接全部表必有字段 id。
 *
 * <p>继承分层:带完整公共字段(create_time/update_time/create_by/update_by/is_deleted)的业务表 DO
 * 继承 {@link AuditBaseDO};纯关联表(解绑逻辑删除,无审计字段)直接继承本类。
 * create_time/update_time 由数据库 DEFAULT CURRENT_TIMESTAMP 维护,
 * 应用层不做自动填充。</p>
 *
 * <p>使用 @Getter/@Setter 而非 @Data:DO 不参与集合去重与值比较,
 * 避免继承场景下 equals/hashCode 的语义陷阱。</p>
 */
@Getter
@Setter
public abstract class BaseDO {

    /** 主键,数据库自增 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
}
