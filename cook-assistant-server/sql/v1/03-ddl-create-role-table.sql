CREATE TABLE IF NOT EXISTS `role` (
  `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code`        VARCHAR(32)     NOT NULL COMMENT '角色编码,如 admin、user',
  `name`        VARCHAR(32)     NOT NULL COMMENT '角色名,如 管理员',
  `sort`        INT             NOT NULL DEFAULT 0 COMMENT '排序值,小者在前',
  `remark`      VARCHAR(255)    NULL     COMMENT '备注',
  `create_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表';
