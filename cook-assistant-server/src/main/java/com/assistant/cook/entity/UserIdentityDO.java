package com.assistant.cook.entity;

import com.assistant.cook.common.entity.CreateBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户身份表实体,对应 user_identity 表;身份为用户私有实例,承载该身份的对外展示昵称与头像。
 *
 * <p>表结构:业务列(user_id/nickname/avatar_file_id/status) + 完整审计列
 * (create_time/create_by/update_time/update_by),无 is_deleted(身份停用走 status,
 * 数据保留),故不适用 AuditBaseDO(@TableLogic 会查询不存在的列),
 * 继承 CreateBaseDO 承载 id 与创建列,更新列自声明。</p>
 */
@TableName("user_identity")
@Getter
@Setter
public class UserIdentityDO extends CreateBaseDO {

    /** 归属用户 user.id(逻辑关联,无外键);身份为用户私有实例 */
    private Long userId;

    /** 该身份对外展示昵称 */
    private String nickname;

    /** 该身份头像 file_meta.id(逻辑关联,无外键);为空用默认头像 */
    private Long avatarFileId;

    /** 状态:1=启用,0=禁用;禁用后该身份不可选中使用,数据保留 */
    private Integer status;

    /** 最后修改操作者标识;身份信息变更时由业务层维护 */
    private Long updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
