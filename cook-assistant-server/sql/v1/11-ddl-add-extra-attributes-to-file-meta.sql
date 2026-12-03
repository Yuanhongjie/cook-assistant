ALTER TABLE file_meta
  ADD COLUMN extra_attributes JSON NULL COMMENT '扩展属性JSON,键集合随文件类型开放(真正schema-free,不作查询条件):图片含width/height(单位像素),无额外属性存NULL' AFTER create_by
