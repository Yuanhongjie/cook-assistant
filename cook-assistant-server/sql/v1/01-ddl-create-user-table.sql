CREATE TABLE IF NOT EXISTS `user` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`         VARCHAR(32)     NOT NULL COMMENT '登录名,账号密码登录用',
  `password_hash`    VARCHAR(100)    NULL     COMMENT '密码哈希(BCrypt),未设置密码时为空',
  `nickname`         VARCHAR(32)     NOT NULL COMMENT '昵称',
  `avatar_url`       VARCHAR(255)    NULL     COMMENT '头像 URL',
  `phone`            VARCHAR(20)     NULL     COMMENT '手机号',
  `taste_preference` VARCHAR(64)     NULL     COMMENT '口味偏好,如 微辣、清淡',
  `taboo`            VARCHAR(64)     NULL     COMMENT '忌口,如 香菜、花生',
  `status`           TINYINT         NOT NULL DEFAULT 0 COMMENT '状态:0=正常,1=禁用',
  `last_login_time`  DATETIME        NULL     COMMENT '最近登录时间',
  `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`       TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  UNIQUE KEY `uk_user_phone` (`phone`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表';
