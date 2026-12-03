-- v1.13:为纯关联表 user_role 补 create_by 列
-- 背景:BaseDO 拆分为三层后(CreateBaseDO = id + create_time/create_by),user_role 改继承 CreateBaseDO,
--       表需补齐 create_by 列;create_time 已存在。
-- 说明:create_by 允许 NULL——自助注册场景为本人自助授权,无独立操作人;
--       值由应用层维护,取值语义由业务场景定义(不限定为用户 id),不设数据库默认值。

ALTER TABLE user_role
  ADD COLUMN create_by BIGINT UNSIGNED NULL COMMENT '授权操作者标识;自助注册场景可为空' AFTER role_id;
