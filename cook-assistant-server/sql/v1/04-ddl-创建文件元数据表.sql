CREATE TABLE IF NOT EXISTS file_meta (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  storage_type  TINYINT         NOT NULL DEFAULT 1 COMMENT '存储类型:1=本地磁盘,2=MinIO(预留)',
  storage_key   VARCHAR(255)    NOT NULL COMMENT '存储对象键,如 public/2026/12/02/<32位十六进制>.jpg;前缀与 visibility 一致,不含域名',
  visibility    TINYINT         NOT NULL DEFAULT 1 COMMENT '访问策略:1=公开(直链免鉴权),2=私有(需登录且仅上传人)',
  original_name VARCHAR(255)    NULL     COMMENT '原始文件名,仅用于展示,不参与存储路径',
  content_type  VARCHAR(64)     NOT NULL COMMENT 'MIME 类型,由文件魔数判定,如 image/jpeg',
  file_size     BIGINT UNSIGNED NOT NULL COMMENT '文件字节数',
  biz_type      VARCHAR(32)     NOT NULL COMMENT '业务用途:recipe_cover=菜谱封面,recipe_step=菜谱步骤图,user_avatar=用户头像',
  create_by     BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(上传人);私有文件属主判定依据',
  extra_attributes JSON             NULL     COMMENT '扩展属性JSON,键集合随文件类型开放(真正schema-free,不作查询条件):图片含width/height(单位像素),无额外属性存NULL',
  update_by     BIGINT UNSIGNED NOT NULL COMMENT '最后修改操作者标识;元数据上传后不改,先建列备用',
  create_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted    TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件元数据表';
