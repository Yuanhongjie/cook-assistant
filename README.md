# cook-assistant 小厨助手

烹饪助手：微信小程序前端 + Spring Boot 后端。

## 仓库结构

```
cook-assistant/
├── docs/                  # 项目文档（设计文档、接口文档、部署说明）
├── cook-assistant-server/ # 后端 Maven 工程（Java 17 / Spring Boot 3.4.2）
└── cook-assistant-wx/     # 微信小程序前端（原生框架）
```

## 快速开始

### 后端

```bash
cd cook-assistant-server
mvn spring-boot:run        # 本地启动，端口 8080
curl http://localhost:8080/ping   # 健康检查，返回 pong
```

### 前端

微信开发者工具导入 `cook-assistant-wx/` 目录即可（appid：`wx2ed53aae51304773`）。

## 文档

详见 [docs/](docs/README.md)。
