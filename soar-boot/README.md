README

## 本地凭据

将 `.env.example` 复制为 `.env`，填写已启用服务所需的凭据。
Spring Boot 从进程工作目录读取 `.env`，文件采用 Java properties 的 `KEY=value` 格式。
使用 IDE 启动时将工作目录设为 `soar-boot`，也可以直接注入同名环境变量。
