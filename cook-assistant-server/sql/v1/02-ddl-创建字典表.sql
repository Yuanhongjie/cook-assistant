CREATE TABLE IF NOT EXISTS dict_type (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  code        VARCHAR(64)     NOT NULL COMMENT '类型编码,如 ingredient_unit,全局唯一',
  name        VARCHAR(64)     NOT NULL COMMENT '类型名称,如"食材单位"',
  remark      VARCHAR(255)    NULL     COMMENT '备注',
  status      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态:0=停用,1=启用',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  create_by   BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(初始化数据由脚本显式指定)',
  update_by   BIGINT UNSIGNED NOT NULL COMMENT '最后修改操作者标识',
  is_deleted  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dict_type_code (code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典类型表';

CREATE TABLE IF NOT EXISTS dict_data (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  dict_type_id BIGINT UNSIGNED NOT NULL COMMENT '所属字典类型 dict_type.id(逻辑关联,无外键)',
  parent_id    BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父级字典项 dict_data.id,0=根节点',
  code         VARCHAR(64)     NOT NULL COMMENT '项编码,类型内全树唯一,如 g',
  name         VARCHAR(64)     NOT NULL COMMENT '项名称,如"克"',
  sort         INT             NOT NULL DEFAULT 0 COMMENT '排序值,同层内小者在前',
  remark       VARCHAR(255)    NULL     COMMENT '备注',
  status       TINYINT         NOT NULL DEFAULT 1 COMMENT '状态:0=停用,1=启用',
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  create_by    BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(初始化数据由脚本显式指定)',
  update_by    BIGINT UNSIGNED NOT NULL COMMENT '最后修改操作者标识',
  is_deleted   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dict_data_type_code (dict_type_id, code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '字典数据表';
