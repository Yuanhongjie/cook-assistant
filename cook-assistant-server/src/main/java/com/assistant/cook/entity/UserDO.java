package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.AuditBaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户表实体,对应 user 表。
 */
@TableName("user")
@Getter
@Setter
public class UserDO extends AuditBaseDO {

    /** 登录名,账号密码登录用;微信注册未设用户名时为空 */
    private String username;

    /** 密码哈希(BCrypt),未设置密码时为空 */
    private String passwordHash;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatarUrl;

    /** 手机号 */
    private String phone;

    /** 口味偏好,如 微辣、清淡 */
    private String tastePreference;

    /** 忌口,如 香菜、花生 */
    private String taboo;

    /** 状态:0=停用,1=正常 */
    private Integer status;

    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;
}
