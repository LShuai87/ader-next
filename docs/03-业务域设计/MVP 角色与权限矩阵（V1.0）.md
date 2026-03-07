# MVP 角色与权限矩阵（V1.0）

**定位：** 用于首期 MVP 的角色建模、权限码设计、菜单与页面授权、按钮权限、字段权限和数据范围落地。  
**适用范围：** 登录认证、组织与角色权限、主数据、销售、采购、库存、结算、审批等首期模块。  
**上位文档：** `ERP 领域模块划分清单（V1.0）.md`、`../01-设计基线/16-路由与权限协同约定（V1.0）.md`、`../02-总体架构/高密度可扩展智能 ERP 系统设计文档（V1.6 可落地优化版）.md`。  
**配套文档：** `菜单、路由与权限资源模型（V1.0）.md`、`../04-数据与模型/MVP 核心接口契约清单（V1.0）.md`。  
**非目标：** 本文档不覆盖 ABAC 高级策略、不覆盖多账套复杂授权、不单独展开 AI 与自定义模块的独立权限模型；但 AI、导出、打印等读取链路必须复用本文定义的主权限上下文。

---

## 1. 文档目标

本文档解决以下问题：

1. MVP 首期有哪些默认角色。  
2. 每个角色可见哪些模块、页面和动作。  
3. 字段权限和数据范围如何最小化落地。  
4. 前后端如何对齐权限码与授权边界。  
5. 代码实现时哪些权限必须后端强校验。

---

## 2. 权限分层模型

本项目统一采用五层权限模型：

1. **菜单权限**：决定是否在导航中显示入口。  
2. **页面权限**：决定是否允许进入列表页、详情页、表单页、报表页。  
3. **动作权限**：决定是否允许新增、编辑、提交、撤回、审批、取消、关闭、导出等动作。  
4. **字段权限**：决定字段是否可见、只读或可编辑。  
5. **数据范围权限**：决定用户看到的是全部、部门、本人的数据。

统一原则：

- 组织边界是所有菜单、页面、动作、字段和数据范围判断的前置条件。  
- 前端负责入口收敛和体验呈现。  
- 后端负责最终校验和数据裁剪。  
- 多角色合并时，菜单 / 页面 / 动作按角色并集收敛；字段权限与数据范围取最严格或显式配置结果。  
- 导出、审批、打印、AI、接口批量操作不能绕过后端权限链。  
- 字段权限和数据范围权限必须可被审计和复盘。

### 2.1 推荐判定顺序

后端建议按以下顺序执行权限判断：

1. 先判组织 / 仓库 / 业务主体边界。  
2. 再判页面或资源访问资格。  
3. 再判具体动作权限。  
4. 再在查询与响应阶段施加字段裁剪。  
5. 最后在查询层拼接数据范围条件。

这样可以避免“页面能进但接口越权”或“字段隐藏但导出泄露”的分叉问题。

---

## 3. MVP 角色清单

| 角色编码 | 角色名称 | 主要职责 | 默认数据范围 |
| --- | --- | --- | --- |
| `SYS_ADMIN` | 系统管理员 | 用户、角色、字典、菜单、参数维护，拥有全局管理权限 | 全部 |
| `SALES_MANAGER` | 销售主管 | 销售团队管理、销售订单审核、客户查看与协调 | 本部门 / 指定团队 |
| `SALES_CLERK` | 销售专员 | 客户跟进、销售订单录入、提交、查看本人订单 | 本人 |
| `PURCHASE_MANAGER` | 采购主管 | 采购团队管理、采购订单审核、供应商协同 | 本部门 / 指定团队 |
| `PURCHASE_CLERK` | 采购专员 | 采购订单录入、提交、查看本人采购单 | 本人 |
| `WAREHOUSE_MANAGER` | 仓库主管 | 仓库权限分配、库存校验、出入库复核、盘点组织 | 指定仓库 |
| `WAREHOUSE_CLERK` | 仓库专员 | 入库、出库、库存查询、库存事务执行 | 指定仓库 |
| `FINANCE_CLERK` | 财务专员 | 应收应付、收付款、核销、对账 | 全部业务主体 / 指定组织 |
| `APPROVER` | 审批人 | 审批销售、采购、付款等待办事项 | 待审对象范围 |
| `AUDITOR` | 审计/稽核 | 查询操作日志、业务审计日志和导出留痕 | 全部只读 |

> MVP 默认允许一个用户挂多个角色；最终权限按角色并集收敛，但数据范围取最严格或显式配置结果，不简单取并集。

---

## 4. 权限码命名约定

### 4.1 命名格式

推荐统一格式：

```text
{domain}.{resource}.{action}
```

示例：

- `sales.order.page`
- `sales.order.create`
- `sales.order.submit`
- `sales.order.approve`
- `purchase.order.export`
- `inventory.txn.execute`
- `finance.receivable.view-amount`

### 4.2 页面权限锚点约定

为与 `菜单、路由与权限资源模型（V1.0）.md`、路由 `meta` 和接口契约保持一致，MVP 阶段页面入口统一采用：

```text
{domain}.{resource}.page
```

示例：

- `dashboard.home.page`
- `system.role.page`
- `master.customer.page`
- `sales.order.page`
- `purchase.order.page`
- `inventory.txn.page`
- `finance.payable.page`
- `workflow.todo.page`

统一约定：

- 列表页、详情页、只读详情页、执行进度页等“进入型页面”默认复用同一 `.page` 锚点。  
- 新建页、编辑页、复制页等“功能型页面”默认要求：基础 `.page` + 对应动作权限。  
- 不再推荐把 `.view` 作为独立页面权限锚点；对象详情读取默认复用所属页面的 `.page`。  
- `/api/v1/auth/menus` 返回的菜单树、页面权限、动作权限、字段规则和数据范围快照，应与本节锚点保持同源。

### 4.3 动作建议集

统一动作集合优先使用：

- `page`
- `view`
- `create`
- `edit`
- `delete`
- `submit`
- `approve`
- `reject`
- `close`
- `cancel`
- `export`
- `import`
- `execute`
- `reverse`
- `audit`

### 4.4 字段权限建议表达

字段权限不建议为每个字段单独创建角色，而建议采用字段规则表表达：

- `visible`
- `readonly`
- `editable`
- `masked`

字段权限建议以 `resource + field_key` 作为规则主键，例如：

- `sales.order.amount`
- `finance.receivable.unsettledAmount`
- `inventory.balance.availableQty`

---

## 5. 菜单与页面权限矩阵

### 5.1 平台与主数据

| 模块 / 页面 | SYS_ADMIN | SALES_MANAGER | SALES_CLERK | PURCHASE_MANAGER | PURCHASE_CLERK | WAREHOUSE_MANAGER | WAREHOUSE_CLERK | FINANCE_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 用户与角色管理 | Y | N | N | N | N | N | N | N | N | R |
| 字典中心 | Y | R | R | R | R | R | R | R | N | R |
| 客户管理 | Y | Y | Y | R | N | N | N | R | N | R |
| 供应商管理 | Y | N | N | Y | Y | N | N | R | N | R |
| 商品中心 | Y | Y | Y | Y | Y | Y | Y | R | N | R |
| 仓库管理 | Y | R | N | R | N | Y | Y | N | N | R |

说明：

- `Y` 表示可读写。  
- `R` 表示只读。  
- `N` 表示无入口。  
- 具体动作仍需看动作权限表，不等于拥有全部按钮。

### 5.2 交易模块

| 模块 / 页面 | SYS_ADMIN | SALES_MANAGER | SALES_CLERK | PURCHASE_MANAGER | PURCHASE_CLERK | WAREHOUSE_MANAGER | WAREHOUSE_CLERK | FINANCE_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 销售订单列表 / 详情 | Y | Y | Y | R | N | R | R | R | R | R |
| 采购订单列表 / 详情 | Y | R | N | Y | Y | R | R | R | R | R |
| 库存余额 / 流水 | Y | R | R | R | R | Y | Y | R | N | R |
| 入库 / 出库事务 | Y | R | N | R | N | Y | Y | N | N | R |
| 应收 / 收款 | Y | R | R | N | N | N | N | Y | R | R |
| 应付 / 付款 | Y | N | N | R | R | N | N | Y | R | R |
| 审批待办 | Y | R | R | R | R | R | R | R | Y | R |
| 操作日志 / 审计日志 | Y | R | N | R | N | R | N | R | R | Y |

### 5.3 Week 1 页面权限锚点注册表

下表用于把页面矩阵与资源模型、接口契约和 `/api/v1/auth/menus` 返回体统一到同一组页面锚点。

| 页面权限锚点 | 对应页面 / 路由上下文 | 推荐菜单资源 | 说明 |
| --- | --- | --- | --- |
| `dashboard.home.page` | 工作台首页 | `menu.dashboard.home` | 登录后默认落点 |
| `system.role.page` | 角色管理列表 / 详情 | `menu.system.roles` | Week 1 系统管理最小入口 |
| `system.permission.page` | 权限项查询 | `menu.system.permissions` | 权限注册表与资源核对入口 |
| `system.dictionary.page` | 字典中心列表 / 详情 | `menu.system.dictionaries` | 字典配置统一入口 |
| `master.customer.page` | 客户列表 / 详情 | `menu.master.customers` | 详情页默认复用同一锚点 |
| `master.supplier.page` | 供应商列表 / 详情 | `menu.master.suppliers` | 建议与接口契约保持一致 |
| `master.product.page` | 商品列表 / 详情 | `menu.master.products` | 建议与接口契约保持一致 |
| `master.warehouse.page` | 仓库列表 / 详情 | `menu.master.warehouses` | 建议与接口契约保持一致 |
| `sales.order.page` | 销售订单列表 / 详情 | `menu.sales.orders` | 新建 / 编辑页需叠加动作权限 |
| `purchase.order.page` | 采购订单列表 / 详情 | `menu.purchase.orders` | 新建 / 编辑页需叠加动作权限 |
| `inventory.txn.page` | 入库 / 出库事务列表 / 详情 | `menu.inventory.txns` | 提交 / 审核 / 执行走动作权限 |
| `inventory.balance.page` | 库存余额 / 流水 | `menu.inventory.balance` | 查询页统一锚点 |
| `finance.receivable.page` | 应收列表 / 详情 | `menu.finance.receivables` | Week 1 财务主入口之一 |
| `finance.payable.page` | 应付列表 / 详情 | `menu.finance.payables` | 采购结算只读入口 |
| `finance.receipt.page` | 收款单详情 / 处理页 | `menu.finance.receivables` | 新建 / 执行需叠加动作权限 |
| `finance.payment.page` | 付款单详情 / 处理页 | `menu.finance.payables` | 新建 / 执行需叠加动作权限 |
| `workflow.todo.page` | 审批待办列表 / 详情 | `menu.workflow.todos` | 审批详情复用同一锚点 |
| `audit.operation.page` | 操作日志 | `menu.audit.operation` | 旁路查询能力 |
| `audit.change.page` | 审计日志 | `menu.audit.change` | 旁路查询能力 |

补充说明：

- 菜单资源用于导航投影，不替代页面锚点本身。  
- 详情页和只读页不再单独发明 `.view` 权限码。  
- 页面能进只代表通过入口校验，按钮、字段和数据范围仍需继续收口。

---

## 6. 动作权限最小集合

### 6.1 销售订单

| 权限码 | SYS_ADMIN | SALES_MANAGER | SALES_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- | --- |
| `sales.order.page` | Y | Y | Y | R | R |
| `sales.order.create` | Y | Y | Y | N | N |
| `sales.order.edit` | Y | Y | Y | N | N |
| `sales.order.submit` | Y | Y | Y | N | N |
| `sales.order.withdraw` | Y | Y | Y | N | N |
| `sales.order.cancel` | Y | Y | Y | N | N |
| `sales.order.approve` | Y | Y | N | Y | N |
| `sales.order.reject` | Y | Y | N | Y | N |
| `sales.order.close` | Y | Y | N | N | N |
| `sales.order.export` | Y | Y | Y | R | R |

### 6.2 采购订单

| 权限码 | SYS_ADMIN | PURCHASE_MANAGER | PURCHASE_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- | --- |
| `purchase.order.page` | Y | Y | Y | R | R |
| `purchase.order.create` | Y | Y | Y | N | N |
| `purchase.order.edit` | Y | Y | Y | N | N |
| `purchase.order.submit` | Y | Y | Y | N | N |
| `purchase.order.withdraw` | Y | Y | Y | N | N |
| `purchase.order.cancel` | Y | Y | Y | N | N |
| `purchase.order.approve` | Y | Y | N | Y | N |
| `purchase.order.reject` | Y | Y | N | Y | N |
| `purchase.order.close` | Y | Y | N | N | N |
| `purchase.order.export` | Y | Y | Y | R | R |

### 6.3 库存事务

| 权限码 | SYS_ADMIN | WAREHOUSE_MANAGER | WAREHOUSE_CLERK | AUDITOR |
| --- | --- | --- | --- | --- |
| `inventory.txn.page` | Y | Y | Y | R |
| `inventory.txn.create` | Y | Y | Y | N |
| `inventory.txn.approve` | Y | Y | Y | N |
| `inventory.txn.execute` | Y | Y | Y | N |
| `inventory.txn.cancel` | Y | Y | N | N |
| `inventory.balance.page` | Y | Y | Y | R |
| `inventory.balance.export` | Y | Y | Y | R |
| `inventory.count.page` | Y | Y | Y | R |

### 6.4 结算与核销

| 权限码 | SYS_ADMIN | FINANCE_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- |
| `finance.receivable.page` | Y | Y | R | R |
| `finance.payable.page` | Y | Y | R | R |
| `finance.receipt.page` | Y | Y | R | R |
| `finance.receivable.export` | Y | Y | R | R |
| `finance.receipt.create` | Y | Y | N | N |
| `finance.receipt.submit` | Y | Y | N | N |
| `finance.receipt.cancel` | Y | Y | N | N |
| `finance.receipt.approve` | Y | N | Y | N |
| `finance.receipt.execute` | Y | Y | N | N |
| `finance.receipt.reverse` | Y | Y | N | N |
| `finance.payment.page` | Y | Y | R | R |
| `finance.payment.create` | Y | Y | N | N |
| `finance.payment.submit` | Y | Y | N | N |
| `finance.payment.cancel` | Y | Y | N | N |
| `finance.payment.approve` | Y | N | Y | N |
| `finance.payment.execute` | Y | Y | N | N |
| `finance.payment.reverse` | Y | Y | N | N |

### 6.5 审批与审计旁路

| 权限码 | SYS_ADMIN | FINANCE_CLERK | APPROVER | AUDITOR |
| --- | --- | --- | --- | --- |
| `workflow.todo.page` | Y | R | Y | R |
| `workflow.todo.approve` | Y | N | Y | N |
| `workflow.todo.reject` | Y | N | Y | N |
| `audit.operation.page` | Y | R | R | Y |
| `audit.change.page` | Y | R | R | Y |

---

## 7. 字段权限最小规则

### 7.1 金额字段

以下字段默认仅财务、主管、审批相关角色可见完整值：

- 销售订单金额、税额、折扣额
- 采购订单金额、税额
- 应收 / 应付未结金额
- 收款 / 付款金额

默认规则：

- `SALES_CLERK`：可见本人销售单金额。  
- `PURCHASE_CLERK`：可见本人采购单金额。  
- `WAREHOUSE_*`：默认不可见采购和销售金额，仅可见数量。  
- `FINANCE_CLERK`：可见全部结算金额字段。  
- `AUDITOR`：只读可见，不可编辑。

### 7.2 敏感字段

以下字段默认 masked 或仅管理员可见：

- 用户密码散列
- 客户/供应商税号与银行信息
- 内部成本价、结算账户信息
- 审计原值中的敏感个人信息

### 7.3 编辑规则

- 审批通过后的关键金额、数量、业务主体字段默认只读。  
- 已形成库存事实或结算事实的源单关键字段不得直接编辑。  
- 字段可编辑不等于动作可提交，最终以状态机校验为准。

---

## 8. 数据范围规则

### 8.1 范围类型

MVP 统一支持以下数据范围：

- `ALL`：全部数据
- `DEPT`：本部门数据
- `SELF`：本人数据
- `WAREHOUSE`：指定仓库数据
- `ORG`：指定组织数据

### 8.2 模块默认范围

| 模块 | 默认数据范围规则 |
| --- | --- |
| 客户 / 销售订单 | 销售人员默认 `SELF`，主管默认 `DEPT` |
| 供应商 / 采购订单 | 采购人员默认 `SELF`，主管默认 `DEPT` |
| 库存余额 / 流水 | 仓库角色默认 `WAREHOUSE` |
| 应收 / 应付 / 收付款 | 财务默认 `ORG`，管理员 `ALL` |
| 审计与日志 | 稽核和管理员 `ALL`，其他角色按业务对象可见性裁剪 |

### 8.3 后端实现要求

- 数据范围必须在查询层和导出层同时生效。  
- 打印、AI 助理、批量接口等读取链路必须复用同一数据范围上下文。  
- 不允许只靠前端筛选条件模拟数据范围。  
- 审批人与稽核角色可见性必须通过显式规则实现，不允许走临时白名单。  
- 多角色账号的数据范围合并默认取最严格结果，只有显式授权规则才能放宽。

---

## 9. 推荐落地顺序

1. 先落 `SYS_ADMIN`、`SALES_CLERK`、`PURCHASE_CLERK`、`WAREHOUSE_CLERK`、`FINANCE_CLERK` 五个核心角色。  
2. 再补主管角色与 `APPROVER`。  
3. 再补字段权限和数据范围表达。  
4. 最后补 `AUDITOR` 和导出、审计等旁路权限。

---

## 10. 结论

MVP 阶段最重要的不是把权限做“全而复杂”，而是：

- 页面入口清楚；
- 动作权限明确；
- 金额与敏感字段不外泄；
- 数据范围能落到后端查询；
- 审批、导出、打印、AI、日志这些旁路能力也走统一权限链。

只要守住这五点，项目就具备首期可施工的权限基线。
