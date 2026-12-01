-- 前置条件:03-ddl-create-role-table.sql 已执行
INSERT INTO `role` (`id`, `code`, `name`, `sort`, `remark`) VALUES
(1, 'user',  '普通用户', 1, '注册默认角色,微信注册或密码注册后自动绑定'),
(2, 'admin', '管理员',   2, '负责发布初始菜谱、用户角色分配与内容管理');
