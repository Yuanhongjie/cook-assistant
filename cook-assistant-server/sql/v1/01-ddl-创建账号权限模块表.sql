DROP TABLE IF EXISTS user_identity_role;
DROP TABLE IF EXISTS role_permission;
DROP TABLE IF EXISTS user_identity;
DROP TABLE IF EXISTS permission;
DROP TABLE IF EXISTS role;
DROP TABLE IF EXISTS user_wechat;
DROP TABLE IF EXISTS user;

CREATE TABLE IF NOT EXISTS user (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  username        VARCHAR(32)  NULL COMMENT '登录名,账号密码登录用;微信注册未设用户名时为空',
  password_hash   VARCHAR(100) NULL COMMENT '密码哈希(BCrypt),未设置密码时为空',
  phone           VARCHAR(20)  NULL COMMENT '手机号',
  status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态,枚举待定:启用/禁用/已注销等;注销走状态而非删除',
  last_login_time DATETIME     NULL COMMENT '最近登录时间',
  create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  create_by       BIGINT UNSIGNED NULL COMMENT '创建操作者标识;自助注册无操作人上下文,可为空',
  update_by       BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_username (username),
  UNIQUE KEY uk_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账户表,仅登录与封禁管理';

CREATE TABLE IF NOT EXISTS user_wechat (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT UNSIGNED NOT NULL COMMENT '用户 user.id(逻辑关联,无外键)',
  appid       VARCHAR(32)  NOT NULL COMMENT '微信应用 appid',
  openid      VARCHAR(64)  NOT NULL COMMENT '微信 openid(按 appid 维度)',
  unionid     VARCHAR(64)  NULL COMMENT '微信 unionid',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  create_by   BIGINT UNSIGNED NULL COMMENT '创建操作者标识;自助注册无操作人上下文,可为空',
  update_by   BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识',
  is_deleted  TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_wechat_appid_openid (appid, openid),
  KEY idx_user_wechat_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='微信绑定表,一个账户可绑多个微信';

CREATE TABLE IF NOT EXISTS role (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  code        VARCHAR(32)  NOT NULL COMMENT '角色编码,冒号分层,如 recipe:browse、recipe:manage',
  name        VARCHAR(32)  NOT NULL COMMENT '角色名,如 基础浏览、菜谱管理',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1=启用,0=禁用',
  remark      VARCHAR(255) NULL COMMENT '备注',
  create_by   BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(初始化数据由脚本显式指定)',
  update_by   BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表,运行期配置数据(权限点跟代码走,角色由管理员在配置界面维护);无排序字段,默认激活角色由注册模板按 code 指定';

CREATE TABLE IF NOT EXISTS permission (
  id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  code      VARCHAR(64)  NOT NULL COMMENT '权限点编码,如 page:recipe:browse',
  name      VARCHAR(64)  NOT NULL COMMENT '权限点名',
  type      TINYINT      NOT NULL COMMENT '类型:1=页面,2=按钮;按钮必挂页面,页面 parent_id 恒空',
  parent_id BIGINT UNSIGNED NULL COMMENT '父权限点 id',
  sort      INT          NOT NULL DEFAULT 0 COMMENT '排序值,小者在前',
  PRIMARY KEY (id),
  UNIQUE KEY uk_permission_code (code),
  KEY idx_permission_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限点表,代码同步的字典数据';

CREATE TABLE IF NOT EXISTS role_permission (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  role_id       BIGINT UNSIGNED NOT NULL COMMENT '角色 role.id(逻辑关联,无外键)',
  permission_id BIGINT UNSIGNED NOT NULL COMMENT '权限点 permission.id(逻辑关联,无外键)',
  create_by     BIGINT UNSIGNED NOT NULL COMMENT '授予操作者标识(初始化数据由脚本显式指定)',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '授予时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色-权限授予表,运行期配置数据';

CREATE TABLE IF NOT EXISTS user_identity (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id        BIGINT UNSIGNED NOT NULL COMMENT '归属用户 user.id(逻辑关联,无外键);身份为用户私有实例',
  nickname       VARCHAR(32)  NOT NULL COMMENT '该身份对外展示昵称',
  avatar_file_id BIGINT UNSIGNED NULL COMMENT '该身份头像 file_meta.id(逻辑关联,无外键);为空用默认头像',
  status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1=启用,0=禁用;禁用后该身份不可选中使用,数据保留',
  create_by      BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识;注册模板生成时为身份归属用户',
  update_by      BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_user_identity_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份表';

CREATE TABLE IF NOT EXISTS user_identity_role (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  identity_id BIGINT UNSIGNED NOT NULL COMMENT '身份 user_identity.id(逻辑关联,无外键)',
  role_id     BIGINT UNSIGNED NOT NULL COMMENT '角色 role.id(逻辑关联,无外键)',
  create_by   BIGINT UNSIGNED NOT NULL COMMENT '授予操作者标识;注册模板生成时为身份归属用户',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '授予时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_identity_role (identity_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='身份-角色授予表,运行期配置数据';
