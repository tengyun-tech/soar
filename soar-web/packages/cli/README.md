# @soar/cli

多模块后端脚手架会生成 `.env.example`。复制为项目根目录的 `.env` 后填写凭据，
并从项目根目录启动服务。数据库初始化读取目标项目的 `.env`，同名进程环境变量及显式 CLI 参数优先。

`@soar/cli` 提供统一的 `soar create` / `soar init` 脚手架命令，用于创建新的 Soar 前端应用、后端项目或后端服务单元。

也支持通过 `soar init` 生成完整工作区项目。

安装：

```bash
pnpm add -g @soar/cli
```

一次性执行：

```bash
pnpm dlx @soar/cli create crm-sales
pnpm dlx @soar/cli init crm-sales --kind backend
pnpm dlx @soar/cli init --kind db --target-dir ./crm-sales
```

生成完整项目：

```bash
soar init yuedong
```

常用示例：

```bash
soar create crm-sales
soar create portal-admin --kind host
soar init crm-sales --kind backend
soar create billing --kind backend
soar init crm-sales --kind backend-app
soar init --kind db --target-dir ./crm-sales --with-data
soar init yuedong
soar init crm-sales --kind backend --slug crm
soar init crm-sales --kind backend --module sales
soar create crm-sales --framework-version 1.0.0
soar create crm-sales --dry-run
```

后端语义：

```bash
soar init crm-sales --kind backend
soar create billing --kind backend
```

- `soar init <name> --kind backend`: 初始化微服务后端项目结构，默认包含 `deps/`、`shared/`、`svcs/` 和 `infra/`
- `--slug <name>`：覆盖默认项目 slug；例如 `crm-sales` 默认 slug 是 `crm`，可显式改成别的值
- `--module <name>`：覆盖默认模块名；例如 `crm-sales` 默认模块名是 `sales`，service 模块会生成为 `<module>-service`
- `soar create <name> --kind backend`: 在新的微服务后端项目里新增一个服务单元，对应生成 `shared/<slug>-<module>-api` 和 `svcs/<slug>-<module>-service`
- `soar init <name> --kind backend-app`: 直接按给定名字生成单体后端 app 骨架，默认不会再自动拼接 `soar-` 和 `-app`；`slug` 固定为 `soar`，`module` 默认取项目名第一个 `-` 后面的部分，否则取项目名本身

数据库初始化：

```bash
soar init --kind db
soar init --kind db --target-dir ./crm-sales
soar init --kind db --target-dir ./crm-sales --with-data
soar init --kind db --url jdbc:postgresql://127.0.0.1:5432/soar --username postgres --password secret --driver-class-name org.postgresql.Driver
```

- `soar init --kind db`: 在已有 `backend` / `backend-app` 项目中生成 `db/schema.sql` 和 `db/data.sql`
- CLI 参数优先于配置自动识别：`--url`、`--username`、`--password`、`--driver-class-name`
- 默认优先读取 `application-dev.yml`，其次回退到 `application.yml`
- 多模块后端的开发配置可通过 `SOAR_DB_URL`、`SOAR_DB_USERNAME` 和 `SOAR_DB_PASSWORD` 覆盖。默认连接本机 PostgreSQL 的 `soar` 库，账号为 `postgres`
- 正式执行时先验证 PostgreSQL 连接并执行 `SELECT 1`，通过后才生成脚本并执行 SQL
- 默认只执行 `schema.sql`；加上 `--with-data` 后会继续执行 `data.sql`
- 如果没有识别到 datasource 配置，命令仍会生成 SQL 文件，但不会执行数据库初始化
