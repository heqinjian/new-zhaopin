# 校园职聘

面向大学生的实习与校招平台。游客可以搜索、筛选和查看职位。求职者可维护在线简历、上传头像、收藏和投递。招聘者可发布、修改和下架本人职位。

## 本地运行

需要 Java 17、Maven 3.9、MySQL 8、Redis、Node.js 20 或 22，以及 npm。以下命令以 Windows PowerShell 为例。

1. 启动 MySQL 与 Redis。用管理员账号和 `mysql --default-character-set=utf8mb4` 进入 MySQL 终端，执行建库脚本和可选的演示数据脚本。替换路径为项目实际绝对路径。

   ```sql
   SOURCE C:/path/to/campus-job/database/schema.sql
   SOURCE C:/path/to/campus-job/database/demo.sql
   ```

2. 在项目根目录启动后端。用有权读写 `campus_job` 的账号。密码只保存在当前终端的环境变量中。

   ```powershell
   $env:CAMPUS_JOB_DB_USER = Read-Host 'MySQL 用户名'
   $env:CAMPUS_JOB_DB_PASSWORD = Read-Host 'MySQL 密码' -MaskInput
   mvn package
   java -jar target/campus-job-1.0.0.jar
   ```

3. 另开终端启动 Vue 前端。

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

打开 [校园职聘](http://127.0.0.1:5173)。后端 API 默认监听 8080。浏览器可以在 [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html) 查看接口。注册时选择求职者或招聘者，两个身份分别注册账号。空库可先由招聘者发布职位，或导入可选演示数据。

| 环境变量 | 用途 |
| --- | --- |
| `CAMPUS_JOB_DB_URL` | MySQL JDBC 地址，默认 `127.0.0.1:3306/campus_job`，自定义端口时填写完整 JDBC URL |
| `CAMPUS_JOB_DB_USER`、`CAMPUS_JOB_DB_PASSWORD` | MySQL 凭据 |
| `CAMPUS_JOB_REDIS_HOST`、`CAMPUS_JOB_REDIS_PORT`、`CAMPUS_JOB_REDIS_PASSWORD` | Redis 连接，默认 `127.0.0.1:6379` |
| `CAMPUS_JOB_JWT_SECRET` | 可选的 Base64 签名密钥，解码后至少 32 字节。省略时使用进程随机密钥，重启后需要重新登录 |
| `CAMPUS_JOB_UPLOAD_DIR` | 头像目录，默认项目下的 `uploads` |
| `CAMPUS_JOB_API` | Vite 请求转发目标，默认 `http://127.0.0.1:8080` |
| `CAMPUS_JOB_PORT` | 后端 HTTP 端口，默认 8080 |

前端构建执行 `npm run build`。本机检查构建产物可运行 `npm run preview`，默认端口 4173。正式托管前端时，为同源 `/api` 和 `/uploads` 配置到后端的反向代理。简历缓存和头像文件按课程要求采用本机单实例运行方式。

## 验收文档

- [范围与验收](docs/01-范围与验收.md)
- [接口设计](docs/02-接口设计.md) · [OpenAPI 契约](docs/02-接口设计.openapi.yaml)
- [后端构建与运行](docs/03-后端构建与运行.md)
- [后端审查](docs/04-审查记录.md)
- [前端运行与联调](docs/05-前端运行与联调.md)
