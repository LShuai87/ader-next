# Ader Next

`Ader Next` 是基于 `Vue 3 + Vite + PrimeVue + Spring Boot 3` 的 ERP MVP 单仓项目。

## 当前状态

当前已完成 `Week 1 / Phase 0` 的第一批代码骨架：

- `apps/web`：前端主应用骨架，包含登录页、主壳层、权限路由与占位页面
- `apps/api`：后端主应用骨架，包含统一返回体、`traceId`、认证接口与菜单快照接口
- `infra/docker`：本地 PostgreSQL 编排模板
- `scripts/dev`：本地启动辅助脚本

## 目录结构

```text
apps/
  web/        # Vue 3 + Vite + PrimeVue 主应用
  api/        # Spring Boot 3 主应用
infra/
  docker/     # 本地依赖模板
scripts/
  dev/        # 本地启动脚本
  db/         # 数据库辅助脚本
openspec/     # OpenSpec 变更与规格
```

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
