# Ader Next

`Ader Next` 是基于 `Vue 3 + Vite + PrimeVue + Spring Boot 3` 的 ERP MVP 单仓项目，后端工程基线采用 **Maven 多模块 + 单应用部署**。

## 当前状态

当前已完成 `Week 1 / Phase 0` 的第一批代码骨架：

- `apps/web`：前端主应用骨架，包含登录页、主壳层、权限路由与占位页面
- `apps/api`：后端聚合工程骨架，文档基线采用 `boot + common + modules/*` 多模块组织；当前已包含统一返回体、`traceId`、认证接口与菜单快照接口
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
npm run dev
```

## 启动后端

```powershell
cd apps/api
mvn spring-boot:run
```

> 当前仓库代码仍可按以上方式直接启动；完成多模块拆分后，统一从 `boot` 模块执行 `mvn -pl boot -am spring-boot:run`。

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
