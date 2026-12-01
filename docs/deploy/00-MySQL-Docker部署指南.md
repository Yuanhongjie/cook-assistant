# MySQL Docker Compose 部署指南

> 文档编号:00 | 版本:v1.0 | 日期:2026-12-01
> 适用范围:使用仓库根目录 `docker-compose.yml` 在 Linux 服务器上部署「小厨助手」业务库 MySQL 8.0,含首次上线、日常运维、备份恢复与安全要求。

## 1. 方案说明

单容器只跑 MySQL 8.0;后端应用暂不进 compose(后端尚未接入数据库依赖,接入时再扩展)。关键决策如下:

| 决策点 | 取值 | 理由 |
| --- | --- | --- |
| 镜像 | `mysql:8.0` | 对齐建表规范基线 MySQL 8.0;如需锁定小版本,把 tag 改为 `mysql:8.0.x` |
| 端口 | 宿主机 `23306` → 容器 `3306` | 避开常用 3306,降低与本机其他 MySQL 冲突的概率;公网暴露靠云安全组白名单 |
| 数据持久化 | bind mount:宿主机目录 `/home/linch/cookAssistant/volumes/data`(写死在 docker-compose.yml) | 数据文件落在宿主机指定目录,直观可见,备份 / 迁移直接打包目录;首次启动由镜像自动初始化并调整属主,compose 中加 `:Z` 兼容 SELinux |
| 账号 | `root`(管理)+ `cook_app`(业务) | 应用用最小权限业务账号,仅授予业务库权限;root 只做管理操作 |
| 业务库 | `cook_assistant` | 建表规范第 1 节:库名与项目同名,小写下划线 |
| 字符集 / 排序规则 | `utf8mb4` / `utf8mb4_0900_ai_ci` | 建表规范总则,支持 emoji 昵称等场景 |
| 健康检查 | `mysqladmin ping` | `docker compose ps` 能给出 `healthy` 状态,便于判断就绪 |
| 容器日志 | json-file 单文件 10MB × 3 | 防止长期运行把宿主机磁盘写满 |
| 重启策略 | `unless-stopped` | 宿主机重启后自动拉起;手动 `stop` 后不会被意外拉起 |
| 建库建账号 | 靠镜像首次初始化(`MYSQL_DATABASE` / `MYSQL_USER`) | 仅在数据目录为空的首次启动生效,后续改 compose 文件不会同步,见第 6 节 |
| 初始化建表 | 不自动挂载 `docker-entrypoint-initdb.d` | 按 SQL 规范在第 3.5 步人工按编号执行 `sql/v1/` 脚本,顺序可预期 |

账号密码直接写在仓库根目录 `docker-compose.yml` 的 `environment` 段,当前为**示例值**,上线前必须改成强随机密码;该文件随 git 入库,注意仓库可见范围,勿把真实密码提交到公开仓库。

## 2. 前置条件

- 服务器:Linux x86_64(全新机器建议 2 核 4GB、40GB 系统盘起步)。
- 已开通 SSH;云厂商控制台能配置安全组。

### 2.1 安装 Docker(含 compose 插件)

Ubuntu 22.04 / 24.04:

```bash
sudo apt-get update
sudo apt-get install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo systemctl enable --now docker
```

CentOS / Rocky / AlmaLinux:

```bash
sudo dnf -y install dnf-plugins-core
sudo dnf config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
sudo dnf install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo systemctl enable --now docker
```

提示:国内网络下载不动时,可改用官方便捷脚本 `curl -fsSL https://get.docker.com | sudo sh`,或把上面的 `download.docker.com` 替换为 `mirrors.aliyun.com/docker-linux/<发行版>`;拉取镜像慢可配置 daemon.json 的 `registry-mirrors`(加速地址时效性强,按当前可用情况自行选择,能直接拉取则跳过)。

验证安装:

```bash
docker -v                 # Docker version 24+ 即可
docker compose version    # v2.x
```

可选:把部署用户加入 docker 组免 sudo(`sudo usermod -aG docker $USER`,重新登录生效)。

## 3. 首次上线步骤

以下命令默认以 root 或已加入 docker 组的用户执行;项目代码假定放在 `/opt/cook-assistant`。

### 3.1 获取代码

```bash
cd /opt
git clone <仓库地址> cook-assistant   # 已克隆过的改为 git pull
cd cook-assistant
```

### 3.2 修改账号密码(示例值必须替换)

账号密码在 `docker-compose.yml` 的 `environment` 段,当前为示例值(`ChangeMe_Root_2026` / `ChangeMe_App_2026`),上线前必须替换:

```bash
openssl rand -base64 24    # 跑两次,生成两个强密码
vim docker-compose.yml     # 替换 MYSQL_ROOT_PASSWORD 与 MYSQL_PASSWORD 两处
```

可选:限制服务器上其他系统用户读取该文件 `chmod 600 docker-compose.yml`(不影响 git 使用)。

### 3.3 启动

```bash
# 提前建好数据目录(目录不存在时 Docker 也会自动创建;属主由容器首次启动自动调整,无需手工 chown)
sudo mkdir -p /home/linch/cookAssistant/volumes/data
docker compose up -d
```

### 3.4 验证

```bash
docker compose ps          # STATUS 应显示 Up ... (healthy),首次启动约需等待 30~60 秒
docker compose logs --tail=50 mysql
# 确认库、字符集、账号(密码提示处输入 root 密码)
docker exec -it cook-assistant-mysql mysql -uroot -p -e \
  "SHOW DATABASES; SHOW VARIABLES LIKE 'character_set_server'; SHOW VARIABLES LIKE 'collation_server';"
```

预期:能看到 `cook_assistant` 库;`character_set_server = utf8mb4`、`collation_server = utf8mb4_0900_ai_ci`。

### 3.5 初始化表结构(首次)

按《00-MySQL建表规范》第 7 节,建表脚本放在后端工程 `cook-assistant-server/sql/v{n}/`。当前还没有脚本,首次建表时生成后按编号顺序执行:

```bash
MYSQL_ROOT_PASSWORD='替换为你的root密码'
# --default-character-set=utf8mb4 必须携带:docker exec 管道导入时客户端字符集默认可能为 latin1,
# 缺省导入会把 UTF-8 脚本按 latin1 再编码入库,中文全部变乱码(双重编码)
docker exec -i cook-assistant-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --default-character-set=utf8mb4 cook_assistant \
  < cook-assistant-server/sql/v1/01-xxx.sql
# 有多个脚本时按编号逐个执行,顺序不可乱
```

### 3.6 放行端口(仅白名单)

- 云控制台安全组:入方向放行 TCP `23306`,来源只填你自己的固定出口 IP;**禁止 0.0.0.0/0**。
- 宿主机防火墙(如启用)同步放行:`sudo ufw allow from <你的IP> to any port 23306 proto tcp`。
- 验证远程连接(在你自己电脑上):`mysql -h <服务器IP> -P 23306 -u cook_app -p`,连上后 `SHOW DATABASES;` 应只看到 `cook_assistant`(权限受控的表现)。

### 3.7 后端接入时的连接参数(参考)

后端将来引入 MySQL 依赖后,`application.yml` 生产配置参考:

```yaml
spring:
  datasource:
    # 后端与 MySQL 同机部署时用 127.0.0.1;将来后端也容器化则改为服务名 mysql:3306 并接入同一 compose 网络
    url: jdbc:mysql://127.0.0.1:23306/cook_assistant?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: cook_app          # 业务账号,不用 root
    password: "填写cook_app的密码"   # 即 docker-compose.yml 里 MYSQL_PASSWORD 的值
```

`characterEncoding=utf8` 在 MySQL Connector/J 8 中即映射 utf8mb4,emoji 可正常入库。

## 4. 日常运维

### 4.1 常用命令

```bash
docker compose ps                      # 状态(healthy / unhealthy)
docker compose logs -f --tail=100 mysql
docker compose restart mysql
docker compose stop mysql              # 停止
docker compose start mysql
docker compose down                    # 停止并删除容器;宿主机数据目录不受影响,数据不丢
docker compose down -v                 # 本方案为目录挂载,-v 无额外作用;删除数据须手动清理数据目录,严禁在生产随意操作
```

### 4.2 升级小版本(8.0.x)

```bash
cd /opt/cook-assistant
MYSQL_ROOT_PASSWORD='替换为你的root密码'
# 1. 先全量备份
mkdir -p /opt/mysql-backup
docker exec cook-assistant-mysql mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --events --all-databases \
  > /opt/mysql-backup/pre-upgrade-$(date +%F-%H%M).sql
# 2. 拉新镜像并滚动重建(宿主机数据目录不变)
docker compose pull
docker compose up -d
docker compose ps                      # 确认 healthy
docker image prune -f                  # 清理旧镜像
```

### 4.3 每日自动备份

```bash
sudo mkdir -p /opt/mysql-backup
sudo crontab -e
# 加入一行(每天 03:30 备份业务库,保留 7 天;crontab 里 % 必须写成 \%)
30 3 * * * cd /opt/cook-assistant && docker exec cook-assistant-mysql mysqldump -uroot -p'替换为你的root密码' --single-transaction cook_assistant | gzip > /opt/mysql-backup/cook_assistant-$(date +\%F).sql.gz && find /opt/mysql-backup -name '*.sql.gz' -mtime +7 -delete
```

注:crontab 里是明文密码,crontab 文件本身仅本人可读;介意明文可改为调用一个 `chmod 700` 的备份脚本。

建议定期把备份文件同步到异机或对象存储,避免与数据库同盘同命。

### 4.4 恢复

```bash
MYSQL_ROOT_PASSWORD='替换为你的root密码'
gunzip < /opt/mysql-backup/cook_assistant-2026-12-01.sql.gz \
  | docker exec -i cook-assistant-mysql mysql -uroot -p"$MYSQL_ROOT_PASSWORD" cook_assistant
```

## 5. 安全清单

- [ ] 安全组 / 防火墙:23306 仅对白名单 IP 放行,未对公网开放
- [ ] `docker-compose.yml` 中的示例密码已替换为强随机值;必要时服务器上 `chmod 600 docker-compose.yml` 限制其他用户读取
- [ ] 应用连接使用 `cook_app`,root 密码仅管理员掌握
- [ ] 已配置每日备份,且有异机副本
- [ ] 定期关注 MySQL 8.0 安全补丁,按 4.2 升级
- [ ] 服务器 SSH 使用密钥登录、禁用 root 密码登录(服务器层面要求)

## 6. 常见问题

| 现象 | 处理 |
| --- | --- |
| 启动报端口被占用 | `ss -lntp \| grep 23306` 找到占用进程;如需换端口,改 docker-compose.yml 的 `ports` 行后 `docker compose up -d` 重建 |
| 改了 compose 文件里的密码不生效 | 建库建账号只在数据目录首次初始化时执行。改密码请进库执行 `ALTER USER 'cook_app'@'%' IDENTIFIED BY '<新密码>'; FLUSH PRIVILEGES;`,再同步修改 docker-compose.yml |
| JDBC / 图形工具连接失败或报 `No database selected` | 检查连接串是否少了 `/库名`。正确格式 `jdbc:mysql://host:23306/cook_assistant?参数`,`?` 前必须带 `/cook_assistant`;写成 `23306?cook_assistant` 时库名会被驱动当参数忽略,连接能建立但默认库为空(实测 Connector/J 8.4 `SELECT DATABASE()` 返回 null) |
| 远程连不上 | 依次排查:安全组是否放行 23306 且来源 IP 正确 → `docker compose ps` 是否 healthy → 账号密码是否正确 → `docker compose logs mysql` 找报错 |
| 写入 emoji 报错 | 服务端已强制 utf8mb4;检查客户端连接字符集(JDBC 用 `characterEncoding=utf8`,图形工具把连接编码设为 utf8mb4) |
| 导入 SQL 后接口返回中文乱码 | `docker exec -i` 导入未带 `--default-character-set=utf8mb4`,脚本被按 latin1 双重编码入库;须重建受影响表并按 3.5 的命令重新导入,可用 `HEX(LEFT(name,6))` 抽查字节(正确应为 `E5AEB6…` 这类 UTF-8 序列) |
| 表名大小写问题 | Linux 下 MySQL 默认区分表名大小写(`lower_case_table_names=0`),建表规范本身要求全小写,保持一致即可;**不要**事后修改该参数(需重新初始化数据目录) |
| `NOW()` 时间不对 | 容器已设 `TZ=Asia/Shanghai`;若仍异常检查宿主机系统时间与 NTP |
| 数据实际存哪里 | docker-compose.yml 中写死的宿主机目录 `/home/linch/cookAssistant/volumes/data`,`du -sh` 查看占用;迁移服务器推荐用备份恢复方式,有停机窗口也可停容器后直接打包该目录 |
| 启动报 Permission denied(启用 SELinux 的系统) | compose 已用 `:Z` 挂载标记自动重打标签;若仍失败,检查数据目录属主与磁盘写权限,必要时 `sudo chcon -Rt container_file_t /home/linch/cookAssistant/volumes/data` |

## 修订记录

| 版本 | 日期 | 说明 |
| --- | --- | --- |
| v1.0 | 2026-12-01 | 初版:compose 方案说明、首次上线、运维备份、安全清单与常见问题 |
| v1.1 | 2026-12-01 | 数据持久化由 named volume 改为宿主机目录挂载(默认 `/home/linch/cookAssistant/volumes/data`),路径改为 `.env` 可配置项 |
| v1.2 | 2026-12-01 | 移除 `.env` 环境变量方案:端口、数据目录、账号密码全部直接写在 docker-compose.yml(密码为示例值,上线前必须修改) |
| v1.3 | 2026-12-01 | 3.5 导入命令补 `--default-character-set=utf8mb4` 并新增乱码 FAQ:docker exec 管道导入缺省按 latin1 解码,中文会双重编码入库(字典模块联调实测发现) |
