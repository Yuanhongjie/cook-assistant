package com.assistant.cook.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * DO 基类:承接全部业务表的公共字段(id/create_time/update_time/is_deleted)。
 *
 * <p>约定:有完整公共字段的业务表 DO 继承本类,只声明业务字段;
 * 纯关联表若无全套公共字段可不继承。create_time/update_time 由数据库
 * DEFAULT CURRENT_TIMESTAMP 维护,应用层不做自动填充。</p>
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

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除:0=否,1=是 */
    @TableLogic
    private Integer isDeleted;
}
