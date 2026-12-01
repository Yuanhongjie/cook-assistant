package com.assistant.cook.common.wechat;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信小程序配置项,对应 application.yml 的 wechat 前缀。
 *
 * <p>appid 为公开信息;secret 必须通过环境变量 WX_SECRET 注入,不落仓库。
 * secret 为空不做启动校验(避免本地跑测试被迫配密钥),
 * 在登录调用处校验并给出明确错误提示。</p>
 *
 * @param appid  小程序 AppID
 * @param secret 小程序 AppSecret
 */
@ConfigurationProperties(prefix = "wechat")
public record WechatProperties(String appid, String secret) {
}
