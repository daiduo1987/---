# 数码社区 v0.2

本地学习项目。Vue 3 + Spring Boot 3 + Spring JDBC。支持按分类浏览和发布帖子。仅供本机开发，作者为演示身份。

## 快速运行

需要 JDK 21、Maven 3.9、Node.js 24。分别在两个终端启动。

1. 在 backend 运行 mvn verify 和 mvn spring-boot:run。默认 H2 使用四条虚构帖子，重启重置。
2. 在 frontend 运行 npm ci 和 npm run dev。访问 Vite 提示的本地地址。开发代理默认转发到 127.0.0.1 的 18761 端口。

## 可选 MySQL 模式

在 127.0.0.1 的 13316 端口准备支持 TLS 的独立 MySQL 8 实例，创建 utf8mb4 库 digi，给 digi 用户该库的建表、索引、修改结构和读写权限。用环境变量 DIGI_DB_PASSWORD 提供口令。设置 SPRING_PROFILES_ACTIVE 为 mysql 后运行后端。Flyway 首次执行建表与样例脚本，后续启动保留数据。后端端口为 18762，源码开发时需同步修改 frontend/vite.config.js 的代理目标并重启 Vite。

## 验证

后端使用 H2 运行六项测试。前端执行 npm run build。自动检查不连接个人数据库。
