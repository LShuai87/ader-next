# Ader Next

`Ader Next` 是基于 `Vue 3 + Vite + PrimeVue + Spring Boot 3` 的 ERP MVP 单仓项目，后端工程基线采用 **Maven 多模块 + 单应用部署**。

## 当前状态

当前已完成 `Week 1 / Phase 0` 的第一批代码骨架：

- `apps/web`：前端主应用骨架，包含登录页、主壳层、权限路由与占位页面
- `apps/api`：后端多模块聚合工程，已按 `boot + common + modules/identity` 落下骨架，并包含统一返回体、`traceId`、认证接口与菜单快照接口
- `infra/docker`：本地 PostgreSQL 编排模板
- `scripts/dev`：本地启动辅助脚本

## 目录结构

```text
apps/
  web/        # Vue 3 + Vite + PrimeVue 主应用
  api/        # Spring Boot 3 后端聚合工程（boot/common/modules/*）
infra/
  docker/     # 本地依赖模板
scripts/
  dev/        # 本地启动脚本
  db/         # 数据库辅助脚本
openspec/     # OpenSpec 变更与规格
```

## 后端工程约定

- `apps/api` 作为后端父工程，统一承载依赖版本、模块聚合和构建入口
- `boot` 模块负责 Spring Boot 启动、配置装配、Flyway 迁移和运行时资源
- `common` 模块负责跨模块共享能力，业务模块统一放在 `modules/*`
- 工程形态采用多模块，部署形态仍保持单应用，不提前拆微服务

## 运行要求

- Node.js `22+`
- npm `10+`
- Java `21+`
- Maven `3.9+`
- PostgreSQL `16+`（后续切到真实数据库时使用）

> 当前机器默认 JDK 若仍是 Java 8，请先切换到 Java 21 后再启动 `apps/api`。

## 启动前端

```powershell
cd apps/web
npm install
Copy-Item .env.dev.example .env.dev
npm run dev
```

前端环境变量按 `Vite mode` 约定加载：

- `npm run dev` -> `.env.dev`
- `npm run dev:test` -> `.env.test`
- `npm run dev:pre` -> `.env.pre`
- `npm run build:test` -> `.env.test`
- `npm run build:pre` -> `.env.pre`

如需保留个人机器差异，可额外创建 `.env.<mode>.local`，该文件不会进入版本控制。

## 启动后端

```powershell
$env:JAVA_HOME='你的 JDK 21 路径'
$env:DB_USERNAME='你的数据库账号'
$env:DB_PASSWORD='你的数据库密码'
$env:APP_SECURITY_JWT_SECRET='本地开发用至少 32 位密钥'
pwsh ./scripts/dev/start-api.ps1
```

如需直接更新本地数据库并执行认证/菜单冒烟，可运行：

```powershell
$env:JAVA_HOME='你的 JDK 21 路径'
$env:DB_USERNAME='你的数据库账号'
$env:DB_PASSWORD='你的数据库密码'
pwsh ./scripts/dev/smoke-auth.ps1 -EnsureDatabase -DbName ader_next_smoke
```

## 本地演示账号

后端骨架内置了最小演示账号：

- `ADER / admin / admin123`
- `ADER / sales / sales123`
- `ADER / warehouse / warehouse123`

登录成功后，前端会继续拉取：

- `GET /api/v1/auth/me`
- `GET /api/v1/auth/menus`

## OpenSpec

当前实现对应的 OpenSpec 变更：

- `D:\workspace\ader-next\openspec\changes\week1-mvp-foundation\tasks.md`
