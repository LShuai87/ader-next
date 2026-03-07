# MVP 核心表 DDL 草案（V1.0）

**定位：** 为 MVP 阶段数据库初始化、Flyway 首批迁移、实体建模和 Mapper 开发提供可直接落地的表结构草案。  
**适用范围：** 身份权限、字典、主数据、销售、采购、库存、结算、审批、日志与审计。  
**上位文档：** `ERP 数据库与实体草图（V1.0）.md`、`单据状态机设计（V1.0）.md`、`../02-总体架构/ERP 项目前后端技术选型（V1.0）.md`。  
**配套文档：** `MVP 核心接口契约清单（V1.0）.md`。  
**非目标：** 本文档不是最终生产库脚本，不覆盖二期扩展字段高级能力、不覆盖统计宽表和物化视图。

---

## 1. 文档目标

本文档用于回答：

1. MVP 首批迁移至少应建哪些表。  
2. 关键表需要哪些核心字段和约束。  
3. 审计字段、状态字段、组织字段如何统一。  
4. 哪些索引应作为首批默认索引。  
5. Flyway 建表顺序应该如何安排。

---

## 2. 通用字段基线

除纯关联表外，业务表建议统一包含以下字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | `BIGINT` | 主键 |
| `org_id` | `BIGINT` | 组织归属 |
| `status` | `VARCHAR(32)` | 业务状态 |
| `remark` | `VARCHAR(500)` | 备注 |
| `ext_data` | `JSONB` | 低频扩展字段 |
| `version` | `BIGINT` | 乐观锁版本 |
| `created_by` | `BIGINT` | 创建人 |
| `created_at` | `TIMESTAMP` | 创建时间 |
| `updated_by` | `BIGINT` | 更新人 |
| `updated_at` | `TIMESTAMP` | 更新时间 |

推荐默认值：

- `version` 默认 `0`
- `created_at` / `updated_at` 默认 `CURRENT_TIMESTAMP`
- `ext_data` 默认 `'{}'::jsonb`

---

## 3. 建表顺序建议

首批 Flyway 迁移建议按以下顺序拆分：

1. 权限与组织基础表  
2. 字典与主数据表  
3. 销售与采购头行表  
4. 库存事务、余额与流水表  
5. 应收应付与收付款表  
6. 审批、操作日志、审计表  
7. 初始索引、默认字典、初始角色权限数据

---

## 4. 身份、组织与权限

### 4.1 `iam_user`

```sql
create table if not exists iam_user (
  id bigint primary key,
  org_id bigint not null,
  username varchar(64) not null,
  password_hash varchar(255) not null,
  display_name varchar(128) not null,
  status varchar(32) not null,
  mobile varchar(32),
  email varchar(128),
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_iam_user_org_username on iam_user(org_id, username);
```

### 4.2 `iam_role`

```sql
create table if not exists iam_role (
  id bigint primary key,
  org_id bigint not null,
  role_code varchar(64) not null,
  role_name varchar(128) not null,
  status varchar(32) not null,
  remark varchar(500),
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_iam_role_org_code on iam_role(org_id, role_code);
```

### 4.3 `iam_permission` / `iam_user_role` / `iam_role_permission`

```sql
create table if not exists iam_permission (
  id bigint primary key,
  perm_code varchar(128) not null,
  perm_name varchar(128) not null,
  perm_type varchar(32) not null,
  resource_key varchar(128) not null,
  created_at timestamp not null default current_timestamp
);
create unique index if not exists uk_iam_permission_code on iam_permission(perm_code);

create table if not exists iam_user_role (
  id bigint primary key,
  user_id bigint not null,
  role_id bigint not null,
  created_at timestamp not null default current_timestamp
);
create unique index if not exists uk_iam_user_role on iam_user_role(user_id, role_id);

create table if not exists iam_role_permission (
  id bigint primary key,
  role_id bigint not null,
  permission_id bigint not null,
  created_at timestamp not null default current_timestamp
);
create unique index if not exists uk_iam_role_permission on iam_role_permission(role_id, permission_id);
```

---

## 5. 字典与主数据

### 5.1 `sys_dict_type` / `sys_dict_item`

```sql
create table if not exists sys_dict_type (
  id bigint primary key,
  dict_code varchar(64) not null,
  dict_name varchar(128) not null,
  status varchar(32) not null,
  remark varchar(500),
  created_at timestamp not null default current_timestamp,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_sys_dict_type_code on sys_dict_type(dict_code);

create table if not exists sys_dict_item (
  id bigint primary key,
  dict_type_id bigint not null,
  item_code varchar(64) not null,
  item_name varchar(128) not null,
  sort_no integer not null default 0,
  status varchar(32) not null,
  created_at timestamp not null default current_timestamp,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_sys_dict_item_code on sys_dict_item(dict_type_id, item_code);
```

### 5.2 `md_customer`

```sql
create table if not exists md_customer (
  id bigint primary key,
  org_id bigint not null,
  code varchar(64) not null,
  name varchar(128) not null,
  status varchar(32) not null,
  sales_owner_id bigint,
  credit_limit numeric(18, 2) default 0,
  tax_no varchar(64),
  bank_account varchar(128),
  remark varchar(500),
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_md_customer_org_code on md_customer(org_id, code);
create index if not exists idx_md_customer_owner_status on md_customer(sales_owner_id, status);
```

### 5.3 `md_supplier`

```sql
create table if not exists md_supplier (
  id bigint primary key,
  org_id bigint not null,
  code varchar(64) not null,
  name varchar(128) not null,
  status varchar(32) not null,
  buyer_owner_id bigint,
  tax_no varchar(64),
  bank_account varchar(128),
  remark varchar(500),
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_md_supplier_org_code on md_supplier(org_id, code);
create index if not exists idx_md_supplier_owner_status on md_supplier(buyer_owner_id, status);
```

### 5.4 `md_product_sku` / `inv_warehouse`

```sql
create table if not exists md_product_sku (
  id bigint primary key,
  org_id bigint not null,
  sku_code varchar(64) not null,
  sku_name varchar(128) not null,
  category_id bigint,
  base_uom_id bigint,
  status varchar(32) not null,
  spec_json jsonb not null default '{}'::jsonb,
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_md_product_sku_org_code on md_product_sku(org_id, sku_code);

create table if not exists inv_warehouse (
  id bigint primary key,
  org_id bigint not null,
  code varchar(64) not null,
  name varchar(128) not null,
  status varchar(32) not null,
  remark varchar(500),
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_inv_warehouse_org_code on inv_warehouse(org_id, code);
```

---

## 6. 销售与采购头行表

### 6.1 `sal_order` / `sal_order_line`

```sql
create table if not exists sal_order (
  id bigint primary key,
  org_id bigint not null,
  order_no varchar(64) not null,
  customer_id bigint not null,
  owner_id bigint,
  order_date date not null,
  status varchar(32) not null,
  total_amount numeric(18, 2) not null default 0,
  total_tax_amount numeric(18, 2) not null default 0,
  approved_at timestamp,
  remark varchar(500),
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_sal_order_org_no on sal_order(org_id, order_no);
create index if not exists idx_sal_order_customer_status_date on sal_order(customer_id, status, order_date);

create table if not exists sal_order_line (
  id bigint primary key,
  order_id bigint not null,
  line_no integer not null,
  sku_id bigint not null,
  qty numeric(18, 4) not null,
  price numeric(18, 4) not null,
  tax_rate numeric(8, 4) not null default 0,
  line_amount numeric(18, 2) not null default 0,
  delivered_qty numeric(18, 4) not null default 0,
  remark varchar(500)
);
create unique index if not exists uk_sal_order_line_order_line_no on sal_order_line(order_id, line_no);
```

### 6.2 `pur_order` / `pur_order_line`

```sql
create table if not exists pur_order (
  id bigint primary key,
  org_id bigint not null,
  order_no varchar(64) not null,
  supplier_id bigint not null,
  owner_id bigint,
  order_date date not null,
  status varchar(32) not null,
  total_amount numeric(18, 2) not null default 0,
  total_tax_amount numeric(18, 2) not null default 0,
  approved_at timestamp,
  remark varchar(500),
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_pur_order_org_no on pur_order(org_id, order_no);
create index if not exists idx_pur_order_supplier_status_date on pur_order(supplier_id, status, order_date);

create table if not exists pur_order_line (
  id bigint primary key,
  order_id bigint not null,
  line_no integer not null,
  sku_id bigint not null,
  qty numeric(18, 4) not null,
  price numeric(18, 4) not null,
  tax_rate numeric(8, 4) not null default 0,
  line_amount numeric(18, 2) not null default 0,
  received_qty numeric(18, 4) not null default 0,
  remark varchar(500)
);
create unique index if not exists uk_pur_order_line_order_line_no on pur_order_line(order_id, line_no);
```

---

## 7. 库存事务、余额与流水

### 7.1 `inv_stock_txn` / `inv_stock_txn_line`

```sql
create table if not exists inv_stock_txn (
  id bigint primary key,
  org_id bigint not null,
  txn_no varchar(64) not null,
  txn_type varchar(32) not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  warehouse_id bigint not null,
  status varchar(32) not null,
  txn_time timestamp not null,
  remark varchar(500),
  ext_data jsonb not null default '{}'::jsonb,
  version bigint not null default 0,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_inv_stock_txn_org_no on inv_stock_txn(org_id, txn_no);
create index if not exists idx_inv_stock_txn_biz on inv_stock_txn(biz_type, biz_id);

create table if not exists inv_stock_txn_line (
  id bigint primary key,
  txn_id bigint not null,
  line_no integer not null,
  sku_id bigint not null,
  location_id bigint,
  lot_no varchar(64),
  qty numeric(18, 4) not null,
  direction varchar(16) not null,
  remark varchar(500)
);
create unique index if not exists uk_inv_stock_txn_line_txn_line_no on inv_stock_txn_line(txn_id, line_no);
```

### 7.2 `inv_stock_balance` / `inv_stock_ledger`

```sql
create table if not exists inv_stock_balance (
  id bigint primary key,
  org_id bigint not null,
  warehouse_id bigint not null,
  location_id bigint,
  sku_id bigint not null,
  lot_no varchar(64),
  on_hand_qty numeric(18, 4) not null default 0,
  available_qty numeric(18, 4) not null default 0,
  locked_qty numeric(18, 4) not null default 0,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_inv_stock_balance_unique on inv_stock_balance(warehouse_id, location_id, sku_id, coalesce(lot_no, ''));

create table if not exists inv_stock_ledger (
  id bigint primary key,
  org_id bigint not null,
  warehouse_id bigint not null,
  location_id bigint,
  sku_id bigint not null,
  lot_no varchar(64),
  biz_type varchar(32) not null,
  biz_id bigint not null,
  before_qty numeric(18, 4) not null,
  change_qty numeric(18, 4) not null,
  after_qty numeric(18, 4) not null,
  txn_time timestamp not null,
  created_at timestamp not null default current_timestamp
);
create index if not exists idx_inv_stock_ledger_sku_wh_time on inv_stock_ledger(sku_id, warehouse_id, txn_time);
create index if not exists idx_inv_stock_ledger_biz on inv_stock_ledger(biz_type, biz_id);
```

---

## 8. 结算表

### 8.1 `fin_receivable` / `fin_payable`

```sql
create table if not exists fin_receivable (
  id bigint primary key,
  org_id bigint not null,
  receivable_no varchar(64) not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  customer_id bigint not null,
  amount numeric(18, 2) not null,
  unsettled_amount numeric(18, 2) not null,
  status varchar(32) not null,
  due_date date,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_receivable_org_no on fin_receivable(org_id, receivable_no);
create index if not exists idx_fin_receivable_customer_status on fin_receivable(customer_id, status);

create table if not exists fin_payable (
  id bigint primary key,
  org_id bigint not null,
  payable_no varchar(64) not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  supplier_id bigint not null,
  amount numeric(18, 2) not null,
  unsettled_amount numeric(18, 2) not null,
  status varchar(32) not null,
  due_date date,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_payable_org_no on fin_payable(org_id, payable_no);
create index if not exists idx_fin_payable_supplier_status on fin_payable(supplier_id, status);
```

### 8.2 `fin_receipt` / `fin_payment` / 核销表

```sql
create table if not exists fin_receipt (
  id bigint primary key,
  org_id bigint not null,
  receipt_no varchar(64) not null,
  customer_id bigint not null,
  receipt_date date not null,
  amount numeric(18, 2) not null,
  status varchar(32) not null,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_receipt_org_no on fin_receipt(org_id, receipt_no);

create table if not exists fin_payment (
  id bigint primary key,
  org_id bigint not null,
  payment_no varchar(64) not null,
  supplier_id bigint not null,
  payment_date date not null,
  amount numeric(18, 2) not null,
  status varchar(32) not null,
  created_by bigint,
  created_at timestamp not null default current_timestamp,
  updated_by bigint,
  updated_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_payment_org_no on fin_payment(org_id, payment_no);

create table if not exists fin_receipt_apply (
  id bigint primary key,
  receipt_id bigint not null,
  receivable_id bigint not null,
  applied_amount numeric(18, 2) not null,
  created_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_receipt_apply on fin_receipt_apply(receipt_id, receivable_id);

create table if not exists fin_payment_apply (
  id bigint primary key,
  payment_id bigint not null,
  payable_id bigint not null,
  applied_amount numeric(18, 2) not null,
  created_at timestamp not null default current_timestamp
);
create unique index if not exists uk_fin_payment_apply on fin_payment_apply(payment_id, payable_id);
```

---

## 9. 审批、日志与审计

### 9.1 `bpm_approval_instance` / `bpm_approval_node`

```sql
create table if not exists bpm_approval_instance (
  id bigint primary key,
  org_id bigint not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  template_code varchar(64) not null,
  status varchar(32) not null,
  current_node_key varchar(64),
  started_at timestamp,
  finished_at timestamp,
  created_at timestamp not null default current_timestamp,
  updated_at timestamp not null default current_timestamp
);
create index if not exists idx_bpm_approval_instance_biz on bpm_approval_instance(biz_type, biz_id);

create table if not exists bpm_approval_node (
  id bigint primary key,
  instance_id bigint not null,
  node_key varchar(64) not null,
  approver_id bigint not null,
  status varchar(32) not null,
  comment varchar(500),
  acted_at timestamp,
  created_at timestamp not null default current_timestamp
);
create index if not exists idx_bpm_approval_node_instance on bpm_approval_node(instance_id, node_key);
```

### 9.2 `log_operation` / `aud_change_log` / `aud_change_item`

```sql
create table if not exists log_operation (
  id bigint primary key,
  org_id bigint not null,
  user_id bigint not null,
  module_code varchar(64) not null,
  action_code varchar(64) not null,
  biz_type varchar(32),
  biz_id bigint,
  result varchar(32) not null,
  cost_ms integer,
  trace_id varchar(64),
  created_at timestamp not null default current_timestamp
);
create index if not exists idx_log_operation_biz on log_operation(biz_type, biz_id, created_at desc);

create table if not exists aud_change_log (
  id bigint primary key,
  org_id bigint not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  change_type varchar(32) not null,
  operator_id bigint not null,
  trace_id varchar(64),
  changed_at timestamp not null default current_timestamp
);
create index if not exists idx_aud_change_log_biz on aud_change_log(biz_type, biz_id, changed_at desc);

create table if not exists aud_change_item (
  id bigint primary key,
  log_id bigint not null,
  field_key varchar(128) not null,
  old_value text,
  new_value text,
  display_old varchar(500),
  display_new varchar(500)
);
create index if not exists idx_aud_change_item_log on aud_change_item(log_id);
```

---

## 10. 首批必须保证的约束

- 业务编码在组织范围内唯一。  
- 订单头行使用显式 `line_no`，不依赖前端数组顺序。  
- 库存余额唯一键必须覆盖仓库、库位、SKU 和批次。  
- 应收应付必须保存 `biz_type + biz_id` 反查来源。  
- 审批实例必须保存业务对象引用。  
- 审计日志必须至少能按 `biz_type + biz_id` 回放关键变更。

---

## 11. 首批不建议直接加入的结构

- 通用万能单据主表  
- 复杂多租户 `tenant_id` 体系  
- 大量 EAV 表替代正常字段  
- 统计宽表和物化视图  
- 自定义字段物理列自动生成机制

---

## 12. 结论

可施工的 DDL 草案不需要第一天就把所有表做到最终态，但必须先把这些东西定住：

- 组织与权限主干；
- 主数据主键与编码；
- 销售 / 采购头行结构；
- 库存余额与流水的一致性模型；
- 应收应付与收付款的反查关系；
- 审批与审计的基本挂接方式。

只要这六层打稳，Flyway 初始化迁移和后端实体层就可以开始搭建。