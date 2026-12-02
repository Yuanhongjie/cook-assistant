-- 菜谱模块建表:主表 + 原料 + 工具 + 步骤 + 标签关联,共 5 张
-- 设计依据见 docs/菜谱模块设计.md;与 src/test/resources/schema.sql 的 H2 适配版字段一一对应

CREATE TABLE IF NOT EXISTS recipe (
  id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  title           VARCHAR(64)     NOT NULL COMMENT '标题',
  cover_file_id   BIGINT UNSIGNED NULL     COMMENT '封面图 file_meta.id(逻辑关联,无外键);草稿期可空',
  summary         VARCHAR(500)    NULL     COMMENT '简介',
  default_serving SMALLINT        NULL     COMMENT '默认份数(几人份)',
  total_minutes   INT             NULL     COMMENT '总耗时(分钟);可由步骤耗时汇总,人工可改',
  difficulty_id   BIGINT UNSIGNED NULL     COMMENT '难度 dict_data.id(逻辑关联,无外键)',
  category_id     BIGINT UNSIGNED NULL     COMMENT '分类 dict_data.id(单选,如:家常菜)',
  tips            VARCHAR(1000)   NULL     COMMENT '补充说明(小贴士)',
  status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态:1=草稿,2=已发布(预留 3=下架)',
  publish_time    DATETIME        NULL     COMMENT '首次发布时间;草稿为 NULL',
  create_by       BIGINT UNSIGNED NOT NULL COMMENT '创建人(作者)user.id(逻辑关联,无外键);属主判定依据',
  update_by       BIGINT UNSIGNED NULL     COMMENT '最后修改人 user.id',
  create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted      TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  KEY idx_recipe_create_by_status (create_by, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜谱表';

CREATE TABLE IF NOT EXISTS recipe_ingredient (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  recipe_id   BIGINT UNSIGNED NOT NULL COMMENT '所属菜谱 recipe.id(逻辑关联,无外键)',
  name        VARCHAR(64)     NOT NULL COMMENT '原料名称,如:土豆',
  amount      VARCHAR(32)     NULL     COMMENT '用量展示文本,如:2个/适量/少许',
  unit_id     BIGINT UNSIGNED NULL     COMMENT '单位 dict_data.id;可空(适量类无单位)',
  type_id     BIGINT UNSIGNED NULL     COMMENT '类型 dict_data.id:主料/辅料/调料',
  sort_no     INT             NOT NULL DEFAULT 0 COMMENT '展示序号,从 1 递增',
  create_by   BIGINT UNSIGNED NOT NULL COMMENT '创建人 user.id',
  update_by   BIGINT UNSIGNED NULL     COMMENT '最后修改人 user.id',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  KEY idx_ringredient_recipe (recipe_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜谱原料表';

CREATE TABLE IF NOT EXISTS recipe_tool (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  recipe_id    BIGINT UNSIGNED NOT NULL COMMENT '所属菜谱 recipe.id(逻辑关联,无外键)',
  tool_name    VARCHAR(64)     NOT NULL COMMENT '工具名称,自由文本,如:炒锅',
  dict_data_id BIGINT UNSIGNED NULL     COMMENT '字典化工具 dict_data.id(烹饪设备);本期只建列不写值,预留规范',
  sort_no      INT             NOT NULL DEFAULT 0 COMMENT '展示序号,从 1 递增',
  create_by    BIGINT UNSIGNED NOT NULL COMMENT '创建人 user.id',
  update_by    BIGINT UNSIGNED NULL     COMMENT '最后修改人 user.id',
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  KEY idx_rtool_recipe (recipe_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜谱工具表';

CREATE TABLE IF NOT EXISTS recipe_step (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  recipe_id     BIGINT UNSIGNED NOT NULL COMMENT '所属菜谱 recipe.id(逻辑关联,无外键)',
  step_no       INT             NOT NULL COMMENT '步骤序号,从 1 递增',
  description   VARCHAR(1000)   NOT NULL COMMENT '步骤描述',
  image_file_id BIGINT UNSIGNED NULL     COMMENT '步骤图 file_meta.id;可空',
  minutes       INT             NULL     COMMENT '预计耗时(分钟);可空,为烹饪编排预留',
  tool_name     VARCHAR(64)     NULL     COMMENT '占用工具名称;可空,为编排设备占用预留,本期不校验',
  create_by     BIGINT UNSIGNED NOT NULL COMMENT '创建人 user.id',
  update_by     BIGINT UNSIGNED NULL     COMMENT '最后修改人 user.id',
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  KEY idx_rstep_recipe (recipe_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜谱步骤表';

CREATE TABLE IF NOT EXISTS recipe_tag (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  recipe_id    BIGINT UNSIGNED NOT NULL COMMENT '菜谱 recipe.id(逻辑关联,无外键)',
  dict_data_id BIGINT UNSIGNED NOT NULL COMMENT '标签 dict_data.id',
  create_by    BIGINT UNSIGNED NOT NULL COMMENT '创建人 user.id',
  update_by    BIGINT UNSIGNED NULL     COMMENT '最后修改人 user.id',
  create_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted   TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id),
  KEY idx_rtag_recipe (recipe_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '菜谱标签关联表';
