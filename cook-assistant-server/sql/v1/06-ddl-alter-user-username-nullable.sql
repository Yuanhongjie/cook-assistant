ALTER TABLE `user`
  MODIFY COLUMN `username` VARCHAR(32) NULL COMMENT '登录名,账号密码登录用;微信注册未设用户名时为空';
