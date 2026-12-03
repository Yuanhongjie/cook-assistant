-- v1.12:为继承 AuditBaseDO 的既有业务表补齐审计列 create_by / update_by
-- 背景:BaseDO 拆分后 AuditBaseDO 统一承接审计字段(create_time/update_time/create_by/update_by/is_deleted),
--       recipe 5 张表与 file_meta 建表时已含这两列,user / user_wechat / role / dict_type / dict_data 需补列。
-- 说明:create_by 允许 NULL——存量行、系统初始化数据(role / dict)与自助注册(user / user_wechat)
--       无操作者上下文;值由应用层维护,取值语义由业务场景定义(不限定为用户 id),不设数据库默认值。

ALTER TABLE user
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '创建操作者标识;自助注册无操作人上下文,可为空' AFTER update_time,
  ADD COLUMN update_by BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识' AFTER create_by;

ALTER TABLE user_wechat
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '创建操作者标识;自助注册无操作人上下文,可为空' AFTER update_time,
  ADD COLUMN update_by BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识' AFTER create_by;

ALTER TABLE role
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '创建操作者标识;系统初始化数据无操作人,可为空' AFTER update_time,
  ADD COLUMN update_by BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识' AFTER create_by;

ALTER TABLE dict_type
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '创建操作者标识;系统初始化数据无操作人,可为空' AFTER update_time,
  ADD COLUMN update_by BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识' AFTER create_by;

ALTER TABLE dict_data
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '创建操作者标识;系统初始化数据无操作人,可为空' AFTER update_time,
  ADD COLUMN update_by BIGINT UNSIGNED NULL COMMENT '最后修改操作者标识' AFTER create_by;
