-- H2 适配版建表脚本:字段与 sql/v1/ 下对应 DDL 脚本一致,
-- 方言差异:省略 UNSIGNED / 显示宽度 / ON UPDATE CURRENT_TIMESTAMP / ENGINE / CHARSET 子句
-- user 在 H2 中为保留字,JDBC URL 已加 NON_KEYWORDS=USER 放行
CREATE TABLE IF NOT EXISTS user (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  username         VARCHAR(32)  NOT NULL,
  password_hash    VARCHAR(100),
  nickname         VARCHAR(32)  NOT NULL,
  avatar_url       VARCHAR(255),
  phone            VARCHAR(20),
  taste_preference VARCHAR(64),
  taboo            VARCHAR(64),
  status           TINYINT      NOT NULL DEFAULT 0,
  last_login_time  DATETIME,
  create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted       TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  CONSTRAINT uk_user_username UNIQUE (username),
  CONSTRAINT uk_user_phone UNIQUE (phone)
);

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

CREATE TABLE IF NOT EXISTS recipe (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  title           VARCHAR(64)  NOT NULL,
  cover_file_id   BIGINT,
  summary         VARCHAR(500),
  default_serving SMALLINT,
  total_minutes   INT,
  difficulty_id   BIGINT,
  category_id     BIGINT,
  tips            VARCHAR(1000),
  status          TINYINT      NOT NULL DEFAULT 1,
  publish_time    DATETIME,
  create_by       BIGINT       NOT NULL,
  update_by       BIGINT,
  create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted      TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS recipe_ingredient (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  recipe_id   BIGINT       NOT NULL,
  name        VARCHAR(64)  NOT NULL,
  amount      VARCHAR(32),
  unit_id     BIGINT,
  type_id     BIGINT,
  sort_no     INT          NOT NULL DEFAULT 0,
  create_by   BIGINT       NOT NULL,
  update_by   BIGINT,
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted  TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS recipe_tool (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  recipe_id    BIGINT       NOT NULL,
  tool_name    VARCHAR(64)  NOT NULL,
  dict_data_id BIGINT,
  sort_no      INT          NOT NULL DEFAULT 0,
  create_by    BIGINT       NOT NULL,
  update_by    BIGINT,
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted   TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS recipe_step (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  recipe_id     BIGINT        NOT NULL,
  step_no       INT           NOT NULL,
  description   VARCHAR(1000) NOT NULL,
  image_file_id BIGINT,
  minutes       INT,
  tool_name     VARCHAR(64),
  create_by     BIGINT        NOT NULL,
  update_by     BIGINT,
  create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted    TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS recipe_tag (
  id           BIGINT       NOT NULL AUTO_INCREMENT,
  recipe_id    BIGINT       NOT NULL,
  dict_data_id BIGINT       NOT NULL,
  create_by    BIGINT       NOT NULL,
  update_by    BIGINT,
  create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_deleted   TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (id)
);
