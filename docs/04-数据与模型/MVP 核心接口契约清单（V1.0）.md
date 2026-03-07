# MVP 核心接口契约清单（V1.0）

**定位：** 为 MVP 阶段前后端并行开发提供统一的接口命名、请求响应结构、分页筛选模型、错误语义和核心资源清单。  
**适用范围：** 认证、主数据、销售、采购、库存、结算、审批、导入导出等 MVP 模块。  
**上位文档：** `../02-总体架构/ERP 后端开发规范与 DDD 分层约束（V1.0）.md`、`../02-总体架构/ERP 项目前后端技术选型（V1.0）.md`、`../03-业务域设计/MVP 角色与权限矩阵（V1.0）.md`、`../03-业务域设计/菜单、路由与权限资源模型（V1.0）.md`。  
**配套文档：** `单据状态机设计（V1.0）.md`、`MVP 核心表 DDL 草案（V1.0）.md`。  
**非目标：** 本文档不是完整 OpenAPI 导出文件，不枚举所有 DTO 细节，不覆盖二期扩展模块与 AI 接口。

---

## 1. 文档目标

本文档用于统一以下内容：

1. API 命名和资源路径。  
2. 通用请求头、分页结构和返回体。  
3. 稳定错误码和错误语义。  
4. MVP 核心资源的接口清单。  
5. 前后端协作时的最小契约边界。

---

## 2. 通用设计约定

### 2.1 路径命名

统一采用资源化命名：

- `/api/v1/auth/*`
- `/api/v1/customers`
- `/api/v1/sales-orders`
- `/api/v1/purchase-orders`
- `/api/v1/inventory-transactions`
- `/api/v1/receivables`

规则：

- 路径使用小写加中划线。  
- 资源名称用复数。  
- 审批、提交、导出、关闭等动作用子路径显式表达，不用 query 参数暗示。  
- 隐式模式如复制、审批、关闭统一走动作接口，而不是重载更新接口。

### 2.2 请求头约定

| 请求头 | 说明 | 是否必填 |
| --- | --- | --- |
| `Authorization` | Bearer Token | 是 |
| `X-Org-Id` | 当前组织上下文 | 是 |
| `X-Trace-Id` | 前端生成或网关注入的链路 ID | 否，建议 |
| `Idempotency-Key` | 创建、提交、审批等敏感操作的幂等键 | 敏感动作必填 |
| `Accept-Language` | 语言环境 | 否 |
| `Time-Zone` | 时区偏好 | 否 |

### 2.3 返回体约定

统一返回结构建议为：

```json
{
  "code": "OK",
  "message": "success",
  "data": {},
  "traceId": "2cdbf9f0b6c54d1f"
}
```

字段说明：

- `code`：稳定错误码或成功码。  
- `message`：用户可读的简要描述。  
- `data`：业务数据载荷。  
- `traceId`：链路追踪标识。

### 2.4 分页结构约定

分页请求：

```json
{
  "pageNo": 1,
  "pageSize": 20,
  "sortBy": "createdAt",
  "sortDirection": "DESC"
}
```

分页响应：

```json
{
  "items": [],
  "pageNo": 1,
  "pageSize": 20,
  "total": 0
}
```

统一规则：

- 列表接口默认支持分页。  
- `pageSize` 建议默认 `20`，上限 `200`。  
- 排序字段必须显式白名单控制。  
- 复杂筛选统一收敛到 `filter` 对象。

### 2.5 页面权限锚点约定

为与菜单资源模型、前端路由 `meta` 和角色权限矩阵保持一致，接口契约统一采用以下规则：

- 页面入口统一使用 `{domain}.{resource}.page` 作为页面权限锚点。  
- 列表页、详情页、只读详情页、执行进度页等“进入型页面”默认复用同一 `.page`。  
- 新建页、编辑页、复制页等“功能型页面”默认要求：基础 `.page` + 对应动作权限。  
- 不再推荐为对象详情读取单独新增 `.view` 页面权限码；相关详情接口默认复用所属页面的 `.page`。  
- `GET /api/v1/auth/menus` 返回的 `menus`、`defaultRoute`、`pagePermCodes`、`actionPermCodes`、`fieldRules`、`dataScopes` 应与上述锚点同源。

---

## 3. 通用查询对象建议

### 3.1 列表页通用 Query

```json
{
  "keyword": "SO202603",
  "statusList": ["DRAFT", "APPROVED"],
  "ownerId": 1001,
  "dateFrom": "2026-03-01",
  "dateTo": "2026-03-31",
  "pageNo": 1,
  "pageSize": 20,
  "sortBy": "createdAt",
  "sortDirection": "DESC"
}
```

### 3.2 审批与动作类 Command

敏感动作建议统一结构：

```json
{
  "remark": "审批通过",
  "reason": "库存充足",
  "operatorId": 1001
}
```

### 3.3 批量动作请求

```json
{
  "ids": [1, 2, 3],
  "action": "EXPORT"
}
```

---

## 4. 错误码与错误语义

### 4.1 错误码命名规则

统一使用：

```text
{MODULE}_{SCENE}_{REASON}
```

例如：

- `AUTH_UNAUTHORIZED`
- `AUTH_FORBIDDEN`
- `COMMON_PARAM_INVALID`
- `SALES_ORDER_STATUS_INVALID`
- `INVENTORY_STOCK_NOT_ENOUGH`
- `FINANCE_RECEIPT_ALREADY_REVERSED`

### 4.2 MVP 最小错误码集合

| 错误码 | 含义 | HTTP 状态码 |
| --- | --- | --- |
| `OK` | 成功 | `200` |
| `COMMON_PARAM_INVALID` | 参数非法 | `400` |
| `COMMON_NOT_FOUND` | 资源不存在 | `404` |
| `AUTH_UNAUTHORIZED` | 未登录或 Token 无效 | `401` |
| `AUTH_FORBIDDEN` | 无权限 | `403` |
| `COMMON_CONFLICT` | 幂等冲突或状态冲突 | `409` |
| `SALES_ORDER_STATUS_INVALID` | 销售订单状态非法 | `409` |
| `PURCHASE_ORDER_STATUS_INVALID` | 采购订单状态非法 | `409` |
| `INVENTORY_STOCK_NOT_ENOUGH` | 可用库存不足 | `409` |
| `FINANCE_SETTLEMENT_INVALID` | 结算动作不合法 | `409` |
| `WORKFLOW_APPROVAL_INVALID` | 审批动作不合法 | `409` |
| `COMMON_SYSTEM_ERROR` | 未知系统异常 | `500` |

### 4.3 错误响应示例

```json
{
  "code": "INVENTORY_STOCK_NOT_ENOUGH",
  "message": "可用库存不足，无法执行出库",
  "data": null,
  "traceId": "2cdbf9f0b6c54d1f"
}
```

---

## 5. 认证与权限接口

### 5.1 认证

| 方法 | 路径 | 用途 | 权限 |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/login` | 登录 | 公共 |
| `POST` | `/api/v1/auth/logout` | 登出 | 登录用户 |
| `GET` | `/api/v1/auth/me` | 获取当前用户信息、角色、组织与权限摘要 | 登录用户 |
| `GET` | `/api/v1/auth/menus` | 获取当前用户菜单树、默认路由与页面/动作/字段/数据范围快照 | 登录用户 |

返回结构最小集合建议：

- `/api/v1/auth/me`：`user`、`roles`、`org`、`workspace`、`permissionVersion`。  
- `/api/v1/auth/menus`：`permissionVersion`、`defaultRoute`、`menus`、`grants.pagePermCodes`、`grants.actionPermCodes`、`grants.fieldRules`、`grants.dataScopes`。  
- 前端登录成功后建议先拉 `/api/v1/auth/me`，再拉 `/api/v1/auth/menus`，避免菜单树与角色摘要版本不一致。

### 5.2 角色与权限

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/roles` | 角色列表 | `system.role.page` |
| `POST` | `/api/v1/roles` | 创建角色 | `system.role.create` |
| `PUT` | `/api/v1/roles/{id}` | 编辑角色 | `system.role.edit` |
| `GET` | `/api/v1/permissions` | 权限项查询 | `system.permission.page` |

---

## 6. 主数据接口清单

### 6.1 客户

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/customers` | 客户分页列表 | `master.customer.page` |
| `POST` | `/api/v1/customers` | 新增客户 | `master.customer.create` |
| `GET` | `/api/v1/customers/{id}` | 客户详情 | `master.customer.page` |
| `PUT` | `/api/v1/customers/{id}` | 编辑客户 | `master.customer.edit` |
| `POST` | `/api/v1/customers/{id}/enable` | 启用 | `master.customer.edit` |
| `POST` | `/api/v1/customers/{id}/disable` | 停用 | `master.customer.edit` |
| `POST` | `/api/v1/customers/import` | 导入客户 | `master.customer.import` |
| `POST` | `/api/v1/customers/export` | 导出客户 | `master.customer.export` |

### 6.2 供应商 / 商品 / 仓库

主路径建议分别采用：

- `/api/v1/suppliers`
- `/api/v1/products`
- `/api/v1/warehouses`
- `/api/v1/dictionaries`

这些资源统一支持：

- 列表
- 详情
- 创建
- 编辑
- 启停用
- 导入 / 导出（按需）

推荐页面权限锚点：

- 供应商：`master.supplier.page`  
- 商品：`master.product.page`  
- 仓库：`master.warehouse.page`  
- 字典：`system.dictionary.page`

---

## 7. 销售接口清单

### 7.1 销售订单

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/sales-orders` | 销售订单分页列表 | `sales.order.page` |
| `POST` | `/api/v1/sales-orders` | 创建销售订单 | `sales.order.create` |
| `GET` | `/api/v1/sales-orders/{id}` | 销售订单详情 | `sales.order.page` |
| `PUT` | `/api/v1/sales-orders/{id}` | 编辑销售订单 | `sales.order.edit` |
| `POST` | `/api/v1/sales-orders/{id}/submit` | 提交审批 | `sales.order.submit` |
| `POST` | `/api/v1/sales-orders/{id}/withdraw` | 撤回提交 | `sales.order.withdraw` |
| `POST` | `/api/v1/sales-orders/{id}/cancel` | 取消订单 | `sales.order.cancel` |
| `POST` | `/api/v1/sales-orders/{id}/approve` | 审批通过 | `sales.order.approve` |
| `POST` | `/api/v1/sales-orders/{id}/reject` | 审批驳回 | `sales.order.reject` |
| `POST` | `/api/v1/sales-orders/{id}/close` | 关闭订单 | `sales.order.close` |
| `POST` | `/api/v1/sales-orders/export` | 导出列表 | `sales.order.export` |

### 7.2 销售出库关联

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `POST` | `/api/v1/sales-orders/{id}/create-outbound` | 从销售订单生成出库事务 | `sales.order.execute` |
| `GET` | `/api/v1/sales-orders/{id}/execution-summary` | 查看执行进度 | `sales.order.page` |

---

## 8. 采购接口清单

### 8.1 采购订单

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/purchase-orders` | 采购订单分页列表 | `purchase.order.page` |
| `POST` | `/api/v1/purchase-orders` | 创建采购订单 | `purchase.order.create` |
| `GET` | `/api/v1/purchase-orders/{id}` | 采购订单详情 | `purchase.order.page` |
| `PUT` | `/api/v1/purchase-orders/{id}` | 编辑采购订单 | `purchase.order.edit` |
| `POST` | `/api/v1/purchase-orders/{id}/submit` | 提交审批 | `purchase.order.submit` |
| `POST` | `/api/v1/purchase-orders/{id}/withdraw` | 撤回提交 | `purchase.order.withdraw` |
| `POST` | `/api/v1/purchase-orders/{id}/cancel` | 取消订单 | `purchase.order.cancel` |
| `POST` | `/api/v1/purchase-orders/{id}/approve` | 审批通过 | `purchase.order.approve` |
| `POST` | `/api/v1/purchase-orders/{id}/reject` | 审批驳回 | `purchase.order.reject` |
| `POST` | `/api/v1/purchase-orders/{id}/close` | 关闭订单 | `purchase.order.close` |
| `POST` | `/api/v1/purchase-orders/export` | 导出列表 | `purchase.order.export` |

### 8.2 采购入库关联

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `POST` | `/api/v1/purchase-orders/{id}/create-inbound` | 从采购订单生成入库事务 | `purchase.order.execute` |
| `GET` | `/api/v1/purchase-orders/{id}/execution-summary` | 查看执行进度 | `purchase.order.page` |

---

## 9. 库存接口清单

### 9.1 库存事务

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/inventory-transactions` | 库存事务列表 | `inventory.txn.page` |
| `POST` | `/api/v1/inventory-transactions` | 新建库存事务 | `inventory.txn.create` |
| `GET` | `/api/v1/inventory-transactions/{id}` | 事务详情 | `inventory.txn.page` |
| `POST` | `/api/v1/inventory-transactions/{id}/submit` | 提交复核 | `inventory.txn.create` |
| `POST` | `/api/v1/inventory-transactions/{id}/approve` | 审核通过 | `inventory.txn.approve` |
| `POST` | `/api/v1/inventory-transactions/{id}/execute` | 执行库存落账 | `inventory.txn.execute` |
| `POST` | `/api/v1/inventory-transactions/{id}/reverse` | 红冲事务 | `inventory.txn.reverse` |
| `POST` | `/api/v1/inventory-transactions/{id}/cancel` | 取消事务 | `inventory.txn.cancel` |

### 9.2 库存查询

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/inventory-balances` | 当前库存余额分页 | `inventory.balance.page` |
| `GET` | `/api/v1/inventory-ledgers` | 库存流水分页 | `inventory.balance.page` |
| `POST` | `/api/v1/inventory-balances/export` | 导出库存余额 | `inventory.balance.export` |

---

## 10. 结算接口清单

### 10.1 应收应付

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/receivables` | 应收列表 | `finance.receivable.page` |
| `GET` | `/api/v1/receivables/{id}` | 应收详情 | `finance.receivable.page` |
| `GET` | `/api/v1/payables` | 应付列表 | `finance.payable.page` |
| `GET` | `/api/v1/payables/{id}` | 应付详情 | `finance.payable.page` |

### 10.2 收款付款

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `POST` | `/api/v1/receipts` | 创建收款单 | `finance.receipt.create` |
| `GET` | `/api/v1/receipts/{id}` | 收款单详情 | `finance.receipt.page` |
| `POST` | `/api/v1/receipts/{id}/submit` | 提交审批 | `finance.receipt.submit` |
| `POST` | `/api/v1/receipts/{id}/approve` | 审批通过 | `finance.receipt.approve` |
| `POST` | `/api/v1/receipts/{id}/cancel` | 取消收款单 | `finance.receipt.cancel` |
| `POST` | `/api/v1/receipts/{id}/execute` | 执行核销 | `finance.receipt.execute` |
| `POST` | `/api/v1/receipts/{id}/reverse` | 红冲收款 | `finance.receipt.reverse` |
| `POST` | `/api/v1/payments` | 创建付款单 | `finance.payment.create` |
| `GET` | `/api/v1/payments/{id}` | 付款单详情 | `finance.payment.page` |
| `POST` | `/api/v1/payments/{id}/submit` | 提交审批 | `finance.payment.submit` |
| `POST` | `/api/v1/payments/{id}/approve` | 审批通过 | `finance.payment.approve` |
| `POST` | `/api/v1/payments/{id}/cancel` | 取消付款单 | `finance.payment.cancel` |
| `POST` | `/api/v1/payments/{id}/execute` | 执行核销 | `finance.payment.execute` |
| `POST` | `/api/v1/payments/{id}/reverse` | 红冲付款 | `finance.payment.reverse` |

---

## 11. 审批与旁路能力接口清单

### 11.1 审批待办

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/approvals/todos` | 我的待审批列表 | `workflow.todo.page` |
| `GET` | `/api/v1/approvals/{id}` | 审批实例详情 | `workflow.todo.page` |
| `POST` | `/api/v1/approvals/{id}/approve` | 审批通过 | `workflow.todo.approve` |
| `POST` | `/api/v1/approvals/{id}/reject` | 审批驳回 | `workflow.todo.reject` |

### 11.2 日志与审计

| 方法 | 路径 | 用途 | 权限码 |
| --- | --- | --- | --- |
| `GET` | `/api/v1/operation-logs` | 操作日志分页 | `audit.operation.page` |
| `GET` | `/api/v1/change-logs` | 审计日志分页 | `audit.change.page` |

---

## 12. 前后端协作最小规则

- 前端只依赖稳定接口路径、稳定返回结构和稳定错误码。  
- 后端不得在同类接口中混用不同分页结构。  
- 创建、提交、审批、执行、红冲等敏感动作必须支持幂等键。  
- 列表导出默认走显式导出接口，不偷用分页列表接口。  
- 任何状态冲突都返回 `409` 语义，而不是泛化成 `500`。  
- 权限不足与对象不存在必须区分，不得统一返回模糊文案。

---

## 13. 推荐落地顺序

1. 先定义统一返回体、错误码和分页结构。  
2. 再落认证、菜单、主数据接口。  
3. 再落销售、采购、库存、结算主链路接口。  
4. 最后补审批、审计、导入导出等旁路接口。

---

## 14. 结论

MVP 接口契约的关键不在“写到 OpenAPI 多细”，而在先把这些边界锁住：

- 命名统一；
- 返回统一；
- 错误统一；
- 分页统一；
- 敏感动作统一幂等；
- 主链路资源清单完整。

只要这六点一致，前后端就可以并行搭建工程和页面。
