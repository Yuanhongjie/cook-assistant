-- H2 适配版建表脚本:字段与 sql/v1/ 下对应 DDL 脚本一致,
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

CREATE TABLE IF NOT EXISTS file_meta (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  storage_type  TINYINT      NOT NULL DEFAULT 1,
  storage_key   VARCHAR(255) NOT NULL,
  visibility    TINYINT      NOT NULL DEFAULT 1,
  original_name VARCHAR(255),
  content_type  VARCHAR(64)  NOT NULL,
  file_size     BIGINT       NOT NULL,
  biz_type      VARCHAR(32)  NOT NULL,
  create_by     BIGINT       NOT NULL,
  update_by     BIGINT,
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted    TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);
