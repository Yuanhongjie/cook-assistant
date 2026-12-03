-- 前置条件:01 号脚本已执行(角色/权限点表为空表,直接插入)
-- 预置内容:全局角色、权限点、角色-权限授予;显式 id 小号段;create_by 固定 1=admin

INSERT INTO role (id, code, name, status, remark, create_by) VALUES
(1, 'recipe:browse',  '基础浏览',   1, '菜谱浏览,注册模板默认绑定', 1),
(2, 'recipe:manage',  '菜谱管理',   1, '菜谱审核页与审核、删除操作', 1),
(3, 'recipe:publish', '创作工作台', 1, '菜谱发布页与发布操作', 1);

INSERT INTO permission (id, code, name, type, parent_id, sort) VALUES
(1, 'page:recipe:browse',          '菜谱浏览页',   1, NULL, 1),
(2, 'page:recipe:publish',         '菜谱发布页',   1, NULL, 2),
(3, 'page:recipe:review',          '菜谱审核页',   1, NULL, 3),
(4, 'button:recipe:publish',       '发布菜谱按钮', 2, 2,    1),
(5, 'button:recipe:review:pass',   '审核通过按钮', 2, 3,    2),
(6, 'button:recipe:review:reject', '审核驳回按钮', 2, 3,    3),
(7, 'button:recipe:delete',        '删除菜谱按钮', 2, 3,    4);

INSERT INTO role_permission (id, role_id, permission_id, create_by) VALUES
(1, 1, 1, 1),
(2, 2, 3, 1),
(3, 2, 5, 1),
(4, 2, 6, 1),
(5, 2, 7, 1),
(6, 3, 2, 1),
(7, 3, 4, 1);
