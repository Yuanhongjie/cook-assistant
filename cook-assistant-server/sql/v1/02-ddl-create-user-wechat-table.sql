CREATE TABLE IF NOT EXISTS `user_wechat` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户 user.id(逻辑关联,无外键)',
  `appid`       VARCHAR(32)     NOT NULL COMMENT '微信应用 appid',
  `openid`      VARCHAR(64)     NOT NULL COMMENT '微信 openid(按 appid 维度)',
  `unionid`     VARCHAR(64)     NULL     COMMENT '微信 unionid',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_wechat_appid_openid` (`appid`, `openid`),
  KEY `idx_user_wechat_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '微信绑定表,一个账户可绑多个微信';
