# docs

cook-assistant 项目文档目录,存放设计文档、接口文档、部署说明等。

- 后端工程:`cook-assistant-server`(Spring Boot 3.4.2 / Java 17)
- 前端小程序:`cook-assistant-wx`

## 文档索引

### database/
- [00-MySQL建表规范](database/00-MySQL建表规范.md):建表设计规范(基线 MySQL 8.0)——命名、表结构、字段类型、索引设计、建表模板与 SQL 版本记录要求
- SQL 脚本按数据库版本分目录存放于后端工程 `cook-assistant-server/sql/v{n}/`(首次执行变更时创建),目录内按编号顺序存放已执行脚本,即数据库变更历史;升级版本时在旧目录生成 `v{n}-full.sql` 总文件后冻结

### deploy/
- [00-MySQL-Docker部署指南](deploy/00-MySQL-Docker部署指南.md):使用仓库根目录 `docker-compose.yml` 部署 MySQL 8.0——方案说明、首次上线步骤、日常运维与备份恢复、安全清单、常见问题
