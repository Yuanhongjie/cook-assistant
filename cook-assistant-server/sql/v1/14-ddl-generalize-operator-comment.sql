-- v1.14:泛化既有表 create_by / update_by 列注释(去掉 user.id 绑定)
-- 背景:操作者字段定位为通用"操作者标识",语义由业务场景定义,不限定为用户 id
--       (将来可能承接系统任务、后台账号、第三方导入等操作者),列注释不应写死取值实体。
-- 说明:仅改列 COMMENT,列定义(类型 / NULL 性)照抄 information_schema 实测值,不变更约束。
--       建表脚本 09 / 10 为已执行的版本记录,不回改,以本脚本为准。

-- recipe:创建者即菜谱作者,兼属主判定依据
ALTER TABLE recipe
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(菜谱作者);属主判定依据',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识';

ALTER TABLE recipe_ingredient
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识';

ALTER TABLE recipe_step
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识';

ALTER TABLE recipe_tag
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识';

ALTER TABLE recipe_tool
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识';

ALTER TABLE file_meta
  MODIFY COLUMN create_by BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(上传人);私有文件属主判定依据',
  MODIFY COLUMN update_by BIGINT UNSIGNED NULL     COMMENT '最后修改操作者标识;元数据上传后不改,先建列备用';
