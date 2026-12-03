package com.assistant.cook.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.assistant.cook.common.entity.AuditBaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 微信绑定表实体,对应 user_wechat 表;一个账户可绑多个微信。
 */
@TableName("user_wechat")
@Getter
@Setter
public class UserWechatDO extends AuditBaseDO {

    /** 用户 user.id(逻辑关联,无外键) */
    private Long userId;

    /** 微信应用 appid */
    private String appid;

    /** 微信 openid(按 appid 维度) */
    private String openid;

    /** 微信 unionid */
    private String unionid;
}
