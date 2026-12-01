-- H2 适配版建表脚本:字段与 sql/v1/07-ddl-create-dict-table.sql 一致,
-- 方言差异:省略 UNSIGNED / 显示宽度 / ON UPDATE CURRENT_TIMESTAMP / ENGINE / CHARSET 子句
CREATE TABLE IF NOT EXISTS dict_type (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  code        VARCHAR(64)  NOT NULL,
  name        VARCHAR(64)  NOT NULL,
  remark      VARCHAR(255),
  status      TINYINT      NOT NULL DEFAULT 1,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted  TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT uk_dict_type_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS dict_data (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  dict_type_id BIGINT       NOT NULL,
  parent_id    BIGINT       NOT NULL DEFAULT 0,
  code         VARCHAR(64)  NOT NULL,
  name         VARCHAR(64)  NOT NULL,
  sort         INT          NOT NULL DEFAULT 0,
  remark       VARCHAR(255),
  status       TINYINT      NOT NULL DEFAULT 1,
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted   TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT uk_dict_data_type_code UNIQUE (dict_type_id, code)
);
