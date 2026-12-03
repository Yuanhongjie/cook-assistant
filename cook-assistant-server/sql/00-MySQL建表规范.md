# 数据库建表管理规范(MySQL)

> 适用范围:业务项目全部 MySQL 库表的建表设计与 DDL 编写,以及变更 SQL 的版本记录管理。不含日常查询 SQL 与权限管理。

## 1. 总则

1. 数据库版本:**MySQL 8.0**,排序规则统一 `utf8mb4_0900_ai_ci`。
2. 存储引擎统一 **InnoDB**(支持事务、行级锁、崩溃恢复);不使用 MyISAM。
3. 字符集统一 **utf8mb4**。原因:昵称、标题等业务文本可能含 emoji,`utf8mb3` 会直接写入失败。
4. 一个业务项目一个主库,库名与项目同名(小写 + 下划线);禁止为临时需求随意建库。
5. 确需突破本规范(如特殊索引、JSON 字段)须在表设计评审中说明理由并记录。

## 2. 命名规范

| 对象 | 规则 | 示例 |
| --- | --- | --- |
| 库名 | 小写 + 下划线,与项目同名 | `my_app` |
| 表名 | 小写 + 下划线,名词**单数**,格式 `[业务域_]实体`;跨表关联用 `a_b` | `user`、`article`、`article_tag`、`user_role`、`order_item` |
| 视图名 | 同表名规则,小写 + 下划线,名词单数 | `article_stat` |
| 字段名 | 小写 + 下划线,见名知义 | `user_id`、`create_time` |
| 主键 | 固定 `id` | `id` |
| 普通索引 | `idx_{表名简写}_{字段}` | `idx_article_status` |
| 唯一索引 | `uk_{表名简写}_{字段}` | `uk_order_no` |
| 乐观锁字段 | `version` | `version` |
| 逻辑删除字段 | `is_deleted`(0=否,1=是) | `is_deleted` |

补充约束:

1. 禁止使用 MySQL **保留字**作命名(`order`、`group`、`desc`、`range`、`condition` 等);表名应避开关键字,若确需使用非保留关键字同名表(如 `user`),注意兼容性,产生冲突时改名(如 `sys_user`)。
2. 表名、字段名禁止使用反引号包围(写 `article` 不写 \`article\`);禁止使用复数(`articles` ✗)、拼音、无意义缩写(`a1`、`flag2` ✗)。
3. 布尔语义字段以 `is_` / `has_` 开头。
4. 同一含义在不同表中必须同名同类型(如 `user_id` 在所有表中都是 `BIGINT UNSIGNED`)。
5. 视图使用边界:业务增删改查直接操作表,不依赖视图;视图仅用于只读统计 / 报表类聚合场景,禁止通过视图写入业务数据。

## 3. 表结构设计规范

### 3.1 必备字段

除纯关联表可有取舍外,业务表必须包含:

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | `BIGINT UNSIGNED` | `AUTO_INCREMENT` 主键 | 单体应用足够;若未来分库分表再引入分布式 ID,不提前过度设计 |
| `create_time` | `DATETIME` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |
| `create_by` | `BIGINT UNSIGNED` | `NOT NULL` | 创建操作者标识(语义由业务场景定义,不限定为用户 id);初始化数据由脚本显式指定 |
| `update_by` | `BIGINT UNSIGNED` | `NOT NULL` | 最后修改操作者标识(语义由业务场景定义,不限定为用户 id) |
| `is_deleted` | `TINYINT(1)` | `NOT NULL DEFAULT 0` | 逻辑删除标记 |

说明:审计字段(`create_time` / `update_time` / `create_by` / `update_by` / `is_deleted`)凡在表中定义,一律 `NOT NULL`。`create_by` / `update_by` 的值由应用层维护(insert 双填、update 填 `update_by`),取值语义由业务场景定义、不限定为用户 id,不设数据库默认值;初始化 / 种子数据同样必须显式写入操作者值(如 `0` 表示系统)。只创建型表(继承 CreateBaseDO,如纯关联表)按取舍只加 `create_by`,纯 id 表可全不加。可选项:`version`(`INT`,存在并发覆盖风险的表加,如订单状态流转)。

### 3.2 主键与关联

1. 主键统一自增 `BIGINT UNSIGNED`;禁止用 UUID 字符串、业务编号(手机号等)作主键。
2. **禁用物理外键与级联**(FK / ON DELETE CASCADE),关联一致性由应用层保证。原因:外键在高并发写入时产生锁竞争,且使 DDL 变更和数据订正受限。
3. 表间引用统一存 `id` 值,字段名 `{被引实体}_id`(如 `user_id` 引用 `user.id`)。
4. 业务唯一性(如手机号、openid、单号等业务键)用**唯一索引**兜底,不能只靠应用层判重。

### 3.3 删除策略

1. 业务数据一律**逻辑删除**(`is_deleted = 1`),不设物理 DELETE 通道。
2. 含唯一索引的表做逻辑删除时,注意唯一冲突(如同名标签重复添加):可将唯一键改造为 `(业务字段, is_deleted)` 或删除时写入冲突占位值;表设计评审时逐表确认。

### 3.4 其他约束

1. 每张表、每个字段必须有 `COMMENT`;状态类字段必须在注释中写明枚举映射。
2. 字段尽量 `NOT NULL` 并给默认值,避免 NULL 参与比较、聚合时的语义陷阱。
3. 大字段(TEXT / 长文本、图片 URL 列表)拆到扩展表(如正文过长时拆 `_ext` 扩展表),不与高频查询字段混在主表。
4. 单表数据量预期超过 500 万行或 2GB 时,设计阶段即说明拆分思路(一般业务初期远达不到,仅作预留意识)。

## 4. 字段类型规范

| 数据 | 使用类型 | 禁止 / 注意 |
| --- | --- | --- |
| 主键、外键、计数 | `BIGINT UNSIGNED` | 禁止 `INT` 存 id(增长后迁移代价大) |
| 一般整数 | `INT` / `TINYINT`(按取值范围) | 状态、类型用 `TINYINT`,不用 `INT` |
| 金额 | `BIGINT` 存**分**,或 `DECIMAL(M,2)` | **禁止 `FLOAT` / `DOUBLE` 存金额**(精度丢失) |
| 布尔 | `TINYINT(1)`,仅 0/1 | 命名 `is_*`;与 JDBC Boolean 映射兼容 |
| 短字符串 | `VARCHAR(n)`,n 按业务预估 | 禁止一律 `VARCHAR(255)` 滥用;禁止 `VARCHAR` 存数字/时间 |
| 定长编码 | `CHAR(n)`(MD5、固定格式编码) | — |
| 长文本 | `TEXT`,拆扩展表 | 禁止当常态字段放主表 |
| 时间 | `DATETIME`;毫秒级用 `DATETIME(3)` | **禁止 `TIMESTAMP`**(2038 上限)且受时区影响;禁止 `VARCHAR` 存时间;禁止 `0000-00-00` |
| 枚举/状态 | `TINYINT` + COMMENT 枚举映射 | 禁用 MySQL `ENUM` 类型(改值需 DDL,且有隐式转换坑) |
| IP 地址 | `VARCHAR(45)`(兼容 IPv6) | — |
| 半结构化数据 | 8.0 `JSON` 类型,仅限真正 schema-free 且不作为查询条件 | 可预期的字段必须独立成列,不塞 JSON |

## 5. 索引设计规范

1. **索引默认不加**:除用户明确要求外,不自行添加主键以外的任何索引(含唯一索引、联合索引)。判断确有需要时以建议形式提出,写明目标字段、支撑的查询场景、预期收益与写入代价,经确认后再写入 DDL;已建表补索引按第 7 节走新编号变更脚本。
2. 唯一、普通索引命名见第 2 章;主键外的唯一约束必须建成唯一索引(见 3.2 业务唯一性兜底)。唯一索引同样遵循第 1 条:需求中已明确要求的唯一约束可直接落索引,设计阶段新识别的先建议、经确认。
3. 单表索引建议 ≤ 5 个,单个联合索引字段数 ≤ 3;新索引须评估对写入的影响。
4. 联合索引遵循**最左前缀**与"区分度高的列在前、等值列在前范围列在后";按核心查询的 `WHERE + ORDER BY` 实际组合设计,不为每个字段单独建索引。
5. 区分度极低的列(如 `is_deleted` 单列)不单独建索引。
6. 长字符串列的索引可用前缀索引(`idx_xxx (col(16))`),取足够长度保证区分度。
7. 索引是为查询服务的:建表后用核心查询 `EXPLAIN` 抽查执行计划,出现 `Using filesort` / `Using temporary` 需回调整索引设计。

## 6. 建表模板(示例表 `article`,MySQL 8.0)

```sql
CREATE TABLE IF NOT EXISTS article (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  title       VARCHAR(64)     NOT NULL COMMENT '标题',
  cover_url   VARCHAR(255)    NULL     COMMENT '封面图 URL',
  summary     VARCHAR(255)    NULL     COMMENT '摘要',
  view_count  INT             NOT NULL DEFAULT 0 COMMENT '浏览数',
  status      TINYINT         NOT NULL DEFAULT 0 COMMENT '状态:0=草稿,1=已发布,2=下架',
  creator_id  BIGINT UNSIGNED NOT NULL COMMENT '创建操作者标识(语义由业务场景定义)',
  publish_time DATETIME       NULL     COMMENT '发布时间',
  create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted  TINYINT(1)      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0=否,1=是',
  PRIMARY KEY (id)
  -- 非主键索引默认不建(见第 5 节第 1 条);确需索引经确认后添加,如:
  -- KEY idx_article_creator_status (creator_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章表';
```

## 7. SQL 脚本与版本记录

1. 所有建表、表变更与初始化数据 SQL 必须以脚本文件落地,统一放后端工程 `sql/` 目录,**按项目版本分目录存放**:目录版本跟随 `pom.xml` 的项目版本(如项目 1.0.x 期放 `sql/v1/`),项目版本升级(如 1.1)时开新目录;目录内只放**已执行**的脚本,未验证的 SQL 不得入目录。命名 **`{两位编号}-{ddl|data}-{描述}.sql`**:
   - `ddl` = DDL 语句(建表、加列、改索引等结构变更);`data` = 初始化数据(字典、枚举映射、初始账号等配置类基础数据);
   - **配置类数据同样必须记录**:字典、枚举映射、初始账号等基础数据的写入,必须以 `data` 脚本落版本目录,禁止只在应用代码或手工执行中体现、不留脚本;
   - **配置类 SQL 必须显式声明 `id` 值**:`INSERT` 写明 `id` 及关联的 `xxx_id`(如 `INSERT INTO article_tag (id, name) VALUES (1, '家常')`),保证各环境数据完全一致;**禁止不带 `id` 依赖自增、禁止依赖应用层雪花 id 生成**;建议配置数据使用固定小号段(如 ≤ 10000)与业务数据区分。业务运行期数据由应用正常生成 id,不受此限;
   - 编号为两位递增序号(01、02…),在版本目录内从 01 起递增、不复用;
   - 描述见名知义,**用中文**,如 `01-ddl-创建用户表.sql`、`05-data-初始化角色数据.sql`;
   - **脚本文件内禁止文件级注释**:文件头说明、作者、日期、变更说明等一律不写——脚本的编号、类型、描述由文件名唯一承载;表 / 字段的 `COMMENT` 子句不受此限,行内 `--` 注释仅限确有必要处(如说明初始化数据的前置条件)。

   (如后续接入 Flyway 等迁移工具,需按工具要求统一重命名,届时批量处理。)
2. **SQL 即记录**:版本目录就是变更历史——按编号顺序排列的脚本,完整记录库从零到当前的每一次结构 / 数据变更;任何已执行的变更 SQL 必须能在版本目录中找到对应文件,禁止执行不入目录的变更。脚本执行失败不入目录,需要修正时以新编号脚本处理,**不修改已有脚本**。
3. **分支合并撞号处理**:多分支并行开发可能各自追加同号脚本,合并时按以下规则消除冲突:
   - **以主干已执行脚本的编号为准**——被合并进来的重复编号脚本**重编号**为当前最大编号之后的下一个空闲号(同时改文件名),SQL 内容不改写;编号只是目录内顺序号,重命名不违反「不修改已有脚本」(该条防的是改写已执行脚本的 SQL 逻辑);
   - 已在任何环境执行过的脚本**禁止删除或改写内容**;若冲突脚本在两侧分支均已各自执行(同一段变更在不同库各跑过一次),仍各保留一条脚本,以描述后缀区分实际内容;
   - **预防**:发起涉及 `sql/v{n}/` 的合并前,先把分支 rebase 到主干最新,将新脚本顺延到当前最大编号之后,再合并。
4. **版本升级(项目版本升级,v1 → v2)流程**:**仅在项目版本升级时执行**(SNAPSHOT 开发期内新脚本一律在当前版本目录续编号,不新开目录):
   - 升级前核对 v1 目录,确认全部脚本已执行、无失败遗留;
   - 在 `sql/v1/` 生成总文件 **`v1-full.sql`**:v1 全部脚本合并后的最新全量——在空库上按序执行总文件,即可复现 v1 最终的库结构 + 数据;
   - 新建 `sql/v2/`,新脚本从 `01-` 重新编号开始记录;
   - `v1/` 目录自此**冻结为只读归档**,不再追加或修改任何脚本。

## 附录 A:常用字段标准命名

| 字段 | 类型 | 含义 |
| --- | --- | --- |
| `id` | BIGINT UNSIGNED | 主键 |
| `xxx_id` | BIGINT UNSIGNED | 逻辑外键 |
| `name` / `title` | VARCHAR | 名称 / 标题 |
| `status` | TINYINT | 状态(注释枚举) |
| `type` | TINYINT | 类型(注释枚举) |
| `sort` | INT | 排序值,小者在前 |
| `remark` | VARCHAR(255) | 备注 |
| `count` / `num` / `minutes` | INT | 数量 / 编号 / 分钟数,单位写进注释 |
| `create_time` / `update_time` | DATETIME | 创建 / 更新时间 |
| `create_by` / `update_by` | BIGINT UNSIGNED | 操作者标识(语义由业务场景定义) |
| `is_deleted` | TINYINT(1) | 逻辑删除 |
| `version` | INT | 乐观锁版本号 |
