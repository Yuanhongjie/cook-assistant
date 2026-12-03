package com.assistant.cook.entity;

import com.assistant.cook.common.entity.CreateBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户表实体,对应 user 表;仅登录与封禁管理,对外展示昵称头像由身份(user_identity)承载。
 *
 * <p>表结构:id/username/password_hash/phone/status/last_login_time + 审计列
 * (create_time/create_by/update_time/update_by,由 12 号脚本补齐),无 is_deleted
 * (注销走 status 而非删除),故不适用 AuditBaseDO(@TableLogic 会查询不存在的列),
 * 继承 CreateBaseDO 承载 id 与创建列,更新列自声明。</p>
 */
@TableName("user")
@Getter
@Setter
public class UserDO extends CreateBaseDO {

    /** 登录名,账号密码登录用;微信注册未设用户名时为空 */
    private String username;

    /** 密码哈希(BCrypt),未设置密码时为空 */
    private String passwordHash;

    /** 手机号 */
    private String phone;

    /** 状态:1=启用,0=禁用;枚举待定,注销走状态而非删除 */
    private Integer status;

    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;

    /** 最后修改操作者标识;登录刷新最近登录时间等场景由业务层维护,可为空 */
    private Long updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
