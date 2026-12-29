# 像素里 · v0.4

新增 24 篇虚构讨论和 4 张 AI 生成的示意图。每篇支持一张图片，详情、评论、回复、点赞、收藏、关注、个人主页和行为记录均使用本地数据库。使用独立练习库，V4 和 V5 会自动升级并加入教学数据。仅在本机运行。测试脚本 reports/community-browser.cjs 需 Edge 与 playwright-core，在根目录运行，默认目标 http://127.0.0.1:18764/ ，会新增演示账号、评论及图文帖。以下是基础运行方式。

Vue 3、Spring Boot、Spring Security、MyBatis-Plus、Spring JDBC 和 Flyway 组成的本地教学项目。访客可以阅读与筛选；注册或登录后可发帖、查看自己的帖子并退出。保留升级前帖子的作者文字，旧帖没有账号归属。

## 本机开发

使用 JDK 21、Maven 3.9 和 Node 24。在两个终端分别启动。

1. backend 目录执行 mvn verify 和 mvn spring-boot:run。默认 H2 在 127.0.0.1 的 18761 端口提供 API。每次启动重新加载28 条虚构帖子。
2. frontend 目录执行 npm ci 和 npm run dev。打开 Vite 输出的本机地址。确保端口没有被其它版本占用。
3. 点击注册，填写账号、昵称和测试密码，发布一条讨论。刷新后点击“我的帖子”。退出，使用不同账号和相同昵称注册，新账号的列表应为空。

## 可选 MySQL

在本机 13316 端口准备支持 TLS 的独立 MySQL 8 实例，创建 utf8mb4 库 digi，给 digi 用户该库的读写、建表、索引、外键和修改表结构权限。通过运行环境设置 DIGI_DB_PASSWORD 和 SPRING_PROFILES_ACTIVE=mysql。MySQL 模式后端端口为 18764，开发时相应修改 frontend/vite.config.js 的代理端口并重启 Vite。

Flyway 在空库执行 V1 到 V5，已有数据库只执行新增版本。该版本会建账号表、增加可空作者外键与索引。升级前备份已有数据。旧版仍有匿名发帖入口，正式使用前必须停用旧服务。

## 接口与边界

|请求|用途|
|---|---|
|POST /api/auth/register|提交 username、nickname、password，成功返回用户和登录凭证|
|POST /api/auth/login|提交 username、password|
|GET /api/auth/me|获取当前资料|
|POST /api/auth/logout|结束本次登录|
|GET /api/posts|公开列表，可用 category 筛选|
|GET /api/posts/mine|当前用户的帖子，支持相同筛选|
|POST /api/posts|提交 category、title、body，作者由后端确定|

受保护接口使用 Authorization 的 Bearer 凭证。每个账号只保留最近一次登录，凭证最长两小时，重启应用需要重新登录。凭证保存在当前标签页的 sessionStorage。只使用独立测试密码，不要在日志、截图或版本库中存放凭证。本机演示不提供公网部署配置。

## 验证

GitHub Actions 使用 H2 执行后端测试，并检查 Vue 构建。可选的浏览器测试需要 Node 能加载 playwright-core，并在本机安装 Edge。针对独立练习库执行 node reports/accounts-browser.cjs，会创建两个演示账号和一条演示帖。默认目标是本机 18764，可用 DIGI_TEST_URL 指定本机测试页面。
