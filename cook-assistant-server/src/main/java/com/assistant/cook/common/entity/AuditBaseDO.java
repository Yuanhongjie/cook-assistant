package com.assistant.cook.common.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 审计与逻辑删除基类:在 {@link CreateBaseDO}(id + create_time/create_by)之上,
 * 增加更新与逻辑删除语义字段(update_time/update_by/is_deleted),承接业务表完整
 * 公共字段(create_time/update_time/create_by/update_by/is_deleted)。
 *
 * <p>约定:有完整公共字段的业务表 DO 继承本类,只声明业务字段;
 * 只记录创建、无更新语义的表(如纯关联表)继承 {@link CreateBaseDO};
 * 纯 id 表直接继承 {@link BaseDO}。
 * create_time/update_time 由数据库 DEFAULT CURRENT_TIMESTAMP / ON UPDATE 维护,
 * 应用层不做自动填充;create_by/update_by 为操作者标识,语义由业务场景定义
 * (不限定为用户 id),由业务层手动赋值:insert 时两者都填,update 时填 updateBy,
 * 系统初始化 / 自助创建等无操作者上下文场景可空;逻辑删除由
 * @TableLogic 自动处理,MyBatis-Plus 单表查询自动追加 is_deleted = 0 条件。</p>
 */
@Getter
@Setter
public abstract class AuditBaseDO extends CreateBaseDO {

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 最后修改操作者标识;语义由业务场景定义,业务更新时由业务层维护,无变更场景可为 null */
    private Long updateBy;

    /** 逻辑删除:0=否,1=是 */
    @TableLogic
    private Integer isDeleted;
}
