# 运行镜像:仅含 JRE 与应用 fat jar,不做容器内编译
# --platform 钉死 linux/amd64:允许在 Mac(含 Apple Silicon)上构建,产物交付 Linux 服务器
FROM --platform=linux/amd64 eclipse-temurin:17-jre-jammy

ENV TZ=Asia/Shanghai \
    # JVM 参数经环境变量注入,容器内存感知堆上限 + 统一 UTF-8;可在 docker run -e JAVA_OPTS=... 覆盖
    JAVA_OPTS="-Dfile.encoding=UTF-8 -XX:MaxRAMPercentage=75.0"

WORKDIR /app

# 构建前需先在宿主机执行 mvn clean package -DskipTests 产出 fat jar;通配避免 pom 升版后改本文件
COPY target/cook-assistant-server-*.jar app.jar

# 日志(application.yml 相对路径 logs/,落在 WORKDIR 下)与外部配置(Spring Boot 默认读取 ./config/application.yml 覆盖包内配置)均挂容器外
VOLUME ["/app/logs", "/app/config"]

EXPOSE 8080

# exec 形式让 java 成为 1 号进程,stop 信号直达 JVM,停机优雅
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
