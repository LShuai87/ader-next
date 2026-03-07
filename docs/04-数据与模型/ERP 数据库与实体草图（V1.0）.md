# ERP 数据库与实体草图（V1.0）

**来源文档：** `高密度可扩展智能 ERP 系统设计文档（V1.6 可落地优化版）`  
**定位：** 用于数据库设计评审、实体建模、接口 DTO 设计、查询对象设计  
**适用阶段：** MVP 到 Phase 2 主链路闭环阶段

---

## 1. 建模原则

### 1.1 总体原则

- 以 **模块化单体 + 单库事务** 为前提进行首期建模。  
- 以 **业务事实表 + 明细表 + 状态字段 + 审计字段** 作为交易模型基础。  
- 以 **核心物理列 + `ext_data` JSONB** 承载扩展字段，不把高频查询字段塞进 JSONB。  
- 以 **主交易表** 与 **读模型/统计模型** 分离的方式处理复杂查询。  
- 以 **单组织/轻多组织兼容** 为前提，不强推复杂多租户模型。  

### 1.2 命名建议

| 类型 | 建议 |
| --- | --- |
| **主数据表** | `md_*` 前缀，例如 `md_customer` |
| **销售表** | `sal_*` 前缀，例如 `sal_order` |
| **采购表** | `pur_*` 前缀，例如 `pur_order` |
| **库存表** | `inv_*` 前缀，例如 `inv_stock_balance` |
| **结算表** | `fin_*` 前缀，例如 `fin_receivable` |
| **权限与组织表** | `iam_*` / `org_*` 前缀 |
| **日志与通知表** | `log_*` / `msg_*` / `aud_*` 前缀 |
| **扩展表** | `ext_*` 前缀 |

### 1.3 公共字段建议

以下字段建议作为绝大多数业务表的统一基线：

| 字段 | 说明 |
| --- | --- |
| `id` | 主键，建议 `BIGINT` 或雪花 ID |
| `code` | 业务编码，单据/对象可读编号 |
| `status` | 业务状态 |
| `org_id` | 组织归属 |
| `owner_id` | 责任人 / 业务员 |
| `remark` | 备注 |
| `ext_data` | 扩展字段 JSONB |
| `version` | 乐观锁版本 |
| `created_by` / `created_at` | 创建审计字段 |
| `updated_by` / `updated_at` | 更新审计字段 |
| `deleted_flag` | 逻辑删除标记，关键交易表慎用 |

> 建议：交易核心表尽量避免“逻辑删除即消失”的语义，优先使用取消、关闭、红冲等业务状态表达。

---

## 2. 实体分层建议

### 2.1 聚合划分

| 领域 | 聚合根 | 明细 / 从属实体 | 说明 |
| --- | --- | --- | --- |
| **客户域** | 客户 | 联系人、地址、结算信息 | 客户为聚合根 |
| **供应商域** | 供应商 | 联系人、地址、结算信息 | 供应商为聚合根 |
| **商品域** | 商品 SPU / SKU | 条码、单位换算、图片 | 建议 SKU 作为交易引用对象 |
| **仓储域** | 仓库 | 库区、库位 | 首期库位可选 |
| **销售域** | 销售订单 | 销售订单行、发货引用、退货引用 | 行项目不单独暴露仓储事务 |
| **采购域** | 采购订单 | 采购订单行、收货引用、退货引用 | 与销售域对称 |
| **库存域** | 库存事务单 | 库存事务行、批次分配、锁定记录 | 真实库存变化以库存事务为准 |
| **结算域** | 应收/应付单 | 核销记录、收付款记录 | 不建议首期直接做总账聚合 |
| **审批域** | 审批实例 | 审批节点、审批动作 | 与单据弱耦合，通过业务键关联 |
| **通知域** | 通知 | 接收人、发送记录 | 与业务对象通过引用关联 |
| **审计域** | 审计记录 | 字段差异项 | 审计记录 append-only |

### 2.2 事务事实来源

系统中的关键事实建议由以下聚合负责：

- **订单事实**：销售订单、采购订单。  
- **库存事实**：库存事务单、库存流水。  
- **余额事实**：库存余额表、应收应付余额表。  
- **结算事实**：收款、付款、核销。  
- **流程事实**：审批实例、审批动作。  

---

## 3. 核心实体草图

### 3.1 主数据核心关系

```mermaid
erDiagram
    ORG_COMPANY ||--o{ ORG_DEPARTMENT : contains
    ORG_COMPANY ||--o{ IAM_USER : employs
    IAM_USER }o--o{ IAM_ROLE : has

    MD_CUSTOMER ||--o{ MD_CUSTOMER_CONTACT : has
    MD_CUSTOMER ||--o{ MD_CUSTOMER_ADDRESS : has
    MD_SUPPLIER ||--o{ MD_SUPPLIER_CONTACT : has
    MD_SUPPLIER ||--o{ MD_SUPPLIER_ADDRESS : has

    MD_PRODUCT_SPU ||--o{ MD_PRODUCT_SKU : has
    MD_PRODUCT_SKU ||--o{ MD_PRODUCT_BARCODE : has
    MD_PRODUCT_SKU ||--o{ MD_PRODUCT_UOM_RULE : has

    INV_WAREHOUSE ||--o{ INV_LOCATION : has
```

### 3.2 交易核心关系

```mermaid
erDiagram
    SAL_ORDER ||--o{ SAL_ORDER_LINE : contains
    PUR_ORDER ||--o{ PUR_ORDER_LINE : contains

    SAL_ORDER ||--o{ INV_STOCK_TXN : creates
    PUR_ORDER ||--o{ INV_STOCK_TXN : creates

    INV_STOCK_TXN ||--o{ INV_STOCK_TXN_LINE : contains
    INV_STOCK_TXN_LINE }o--|| MD_PRODUCT_SKU : references
    INV_STOCK_TXN_LINE }o--|| INV_WAREHOUSE : happens_in

    SAL_ORDER ||--o{ FIN_RECEIVABLE : generates
    PUR_ORDER ||--o{ FIN_PAYABLE : generates
    FIN_RECEIVABLE ||--o{ FIN_RECEIPT_APPLY : settles
    FIN_PAYABLE ||--o{ FIN_PAYMENT_APPLY : settles
```

### 3.3 协同与扩展关系

```mermaid
erDiagram
    BIZ_DOCUMENT ||--o{ BPM_APPROVAL_INSTANCE : has
    BIZ_DOCUMENT ||--o{ MSG_COMMENT : has
    BIZ_DOCUMENT ||--o{ AUD_CHANGE_LOG : audited_by
    BIZ_DOCUMENT ||--o{ MSG_FOLLOWER : followed_by
    BIZ_DOCUMENT ||--o{ EXT_FIELD_VALUE : extends
```

> `BIZ_DOCUMENT` 在这里是概念抽象，不建议真的建成一张万能父表。实际实现中建议通过 `biz_type + biz_id` 建立引用关系。

---

## 4. 推荐表清单（MVP 核心版）

### 4.1 身份、组织与权限

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `iam_user` | 用户账号 | `username`, `password_hash`, `display_name`, `status`, `org_id` |
| `iam_role` | 角色定义 | `role_code`, `role_name`, `status` |
| `iam_permission` | 权限项 | `perm_code`, `perm_type`, `resource_key` |
| `iam_user_role` | 用户角色关联 | `user_id`, `role_id` |
| `iam_role_permission` | 角色权限关联 | `role_id`, `permission_id` |
| `org_company` | 公司 / 组织 | `code`, `name`, `status` |
| `org_department` | 部门 | `company_id`, `parent_id`, `name` |
| `org_employee` | 员工业务档案 | `user_id`, `employee_no`, `dept_id`, `mobile` |
| `iam_data_scope` | 数据权限规则 | `role_id`, `scope_type`, `scope_expr` |

### 4.2 主数据

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `md_customer` | 客户主档 | `code`, `name`, `status`, `sales_owner_id`, `credit_limit` |
| `md_customer_contact` | 客户联系人 | `customer_id`, `name`, `mobile`, `email` |
| `md_customer_address` | 客户地址 | `customer_id`, `address_type`, `province`, `city`, `detail_address` |
| `md_supplier` | 供应商主档 | `code`, `name`, `status`, `buyer_owner_id` |
| `md_supplier_contact` | 供应商联系人 | `supplier_id`, `name`, `mobile`, `email` |
| `md_supplier_address` | 供应商地址 | `supplier_id`, `address_type`, `province`, `city`, `detail_address` |
| `md_product_spu` | 商品 SPU | `code`, `name`, `category_id`, `brand_id`, `status` |
| `md_product_sku` | 商品 SKU | `spu_id`, `sku_code`, `spec_json`, `base_uom_id`, `status` |
| `md_product_barcode` | 条码 | `sku_id`, `barcode`, `barcode_type` |
| `md_uom` | 计量单位 | `code`, `name`, `precision` |
| `md_product_uom_rule` | 单位换算 | `sku_id`, `from_uom_id`, `to_uom_id`, `ratio` |
| `md_category` | 分类 | `parent_id`, `code`, `name` |
| `inv_warehouse` | 仓库 | `code`, `name`, `org_id`, `status` |
| `inv_location` | 库位 | `warehouse_id`, `code`, `name`, `status` |
| `sys_dict_type` | 字典类型 | `dict_code`, `dict_name` |
| `sys_dict_item` | 字典项 | `dict_type_id`, `item_code`, `item_name`, `sort_no` |

### 4.3 销售与采购

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `sal_order` | 销售订单头 | `order_no`, `customer_id`, `order_date`, `status`, `total_amount`, `approved_at` |
| `sal_order_line` | 销售订单行 | `order_id`, `line_no`, `sku_id`, `qty`, `price`, `tax_rate`, `line_amount` |
| `sal_return_order` | 销售退货单 | `return_no`, `customer_id`, `source_order_id`, `status` |
| `sal_return_order_line` | 销售退货行 | `return_id`, `sku_id`, `qty`, `price` |
| `pur_order` | 采购订单头 | `order_no`, `supplier_id`, `order_date`, `status`, `total_amount`, `approved_at` |
| `pur_order_line` | 采购订单行 | `order_id`, `line_no`, `sku_id`, `qty`, `price`, `tax_rate`, `line_amount` |
| `pur_return_order` | 采购退货单 | `return_no`, `supplier_id`, `source_order_id`, `status` |
| `pur_return_order_line` | 采购退货行 | `return_id`, `sku_id`, `qty`, `price` |

### 4.4 库存

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `inv_stock_txn` | 库存事务单头 | `txn_no`, `txn_type`, `biz_type`, `biz_id`, `warehouse_id`, `status`, `txn_time` |
| `inv_stock_txn_line` | 库存事务行 | `txn_id`, `line_no`, `sku_id`, `location_id`, `lot_no`, `qty`, `direction` |
| `inv_stock_balance` | 当前库存余额 | `warehouse_id`, `location_id`, `sku_id`, `lot_no`, `on_hand_qty`, `available_qty`, `locked_qty` |
| `inv_stock_ledger` | 库存流水 | `warehouse_id`, `location_id`, `sku_id`, `biz_type`, `biz_id`, `before_qty`, `change_qty`, `after_qty` |
| `inv_stock_lock` | 库存锁定 | `sku_id`, `warehouse_id`, `biz_type`, `biz_id`, `locked_qty`, `status` |
| `inv_stock_count` | 盘点单 | `count_no`, `warehouse_id`, `status`, `count_time` |
| `inv_stock_count_line` | 盘点行 | `count_id`, `sku_id`, `system_qty`, `counted_qty`, `diff_qty` |

### 4.5 结算

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `fin_receivable` | 应收单 | `receivable_no`, `biz_type`, `biz_id`, `customer_id`, `amount`, `unsettled_amount`, `status` |
| `fin_payable` | 应付单 | `payable_no`, `biz_type`, `biz_id`, `supplier_id`, `amount`, `unsettled_amount`, `status` |
| `fin_receipt` | 收款单 | `receipt_no`, `customer_id`, `receipt_date`, `amount`, `status` |
| `fin_payment` | 付款单 | `payment_no`, `supplier_id`, `payment_date`, `amount`, `status` |
| `fin_receipt_apply` | 收款核销 | `receipt_id`, `receivable_id`, `applied_amount` |
| `fin_payment_apply` | 付款核销 | `payment_id`, `payable_id`, `applied_amount` |
| `fin_reconciliation` | 对账单 | `recon_no`, `biz_party_type`, `biz_party_id`, `period_start`, `period_end`, `status` |

### 4.6 审批、日志、通知、扩展

| 表名 | 用途 | 关键字段 |
| --- | --- | --- |
| `bpm_approval_instance` | 审批实例 | `biz_type`, `biz_id`, `template_code`, `status`, `current_node_key` |
| `bpm_approval_node` | 审批节点 | `instance_id`, `node_key`, `approver_id`, `status`, `acted_at` |
| `log_operation` | 操作日志 | `user_id`, `module_code`, `action_code`, `biz_type`, `biz_id`, `result`, `cost_ms` |
| `aud_change_log` | 审计主表 | `biz_type`, `biz_id`, `change_type`, `operator_id`, `changed_at` |
| `aud_change_item` | 审计明细 | `log_id`, `field_key`, `old_value`, `new_value`, `display_old`, `display_new` |
| `msg_notification` | 通知 | `recipient_id`, `msg_type`, `title`, `content`, `read_flag`, `biz_type`, `biz_id` |
| `msg_comment` | 评论 | `biz_type`, `biz_id`, `author_id`, `content`, `parent_id` |
| `msg_follower` | 关注关系 | `biz_type`, `biz_id`, `user_id`, `follow_level` |
| `ext_field_def` | 自定义字段定义 | `target_biz_type`, `field_key`, `field_name`, `field_type`, `config_json` |
| `ext_view_def` | 视图配置 | `target_biz_type`, `view_type`, `owner_type`, `owner_id`, `view_json` |

---

## 5. 关键状态建议

### 5.1 单据状态统一建议

建议不同单据尽量收敛到相似状态语义：

- `DRAFT`：草稿  
- `SUBMITTED`：已提交  
- `APPROVING`：审批中  
- `APPROVED`：已通过  
- `PARTIAL`：部分执行  
- `COMPLETED`：已完成  
- `CLOSED`：已关闭  
- `CANCELLED`：已取消  
- `REVERSED`：已红冲 / 已冲销  

### 5.2 库存事务类型建议

- `PUR_INBOUND`：采购入库  
- `SAL_OUTBOUND`：销售出库  
- `SAL_RETURN_IN`：销售退货入库  
- `PUR_RETURN_OUT`：采购退货出库  
- `TRANSFER_OUT` / `TRANSFER_IN`：调拨出 / 入  
- `COUNT_PROFIT` / `COUNT_LOSS`：盘盈 / 盘亏  
- `MANUAL_ADJUST`：手工调整  

---

## 6. 索引与查询建议

### 6.1 必备索引

| 表 | 建议索引 |
| --- | --- |
| `sal_order` | `(org_id, order_no)` 唯一、`(customer_id, status, order_date)` |
| `pur_order` | `(org_id, order_no)` 唯一、`(supplier_id, status, order_date)` |
| `inv_stock_balance` | `(warehouse_id, location_id, sku_id, lot_no)` 唯一 |
| `inv_stock_ledger` | `(sku_id, warehouse_id, txn_time)`、`(biz_type, biz_id)` |
| `fin_receivable` | `(customer_id, status, biz_type, biz_id)` |
| `fin_payable` | `(supplier_id, status, biz_type, biz_id)` |
| `aud_change_log` | `(biz_type, biz_id, changed_at desc)` |
| `msg_notification` | `(recipient_id, read_flag, created_at desc)` |
| `ext_field_def` | `(target_biz_type, field_key)` 唯一 |
| `ext_view_def` | `(target_biz_type, view_type, owner_type, owner_id)` |

### 6.2 JSONB 使用建议

- `ext_data` 仅用于低频扩展字段。  
- 只对明确高价值路径建 GIN / 表达式索引。  
- 当某个扩展字段进入高频列表筛选时，应晋升为物理列。  
- 不在交易核心查询里依赖复杂 JSONB 条件拼装。  

---

## 7. 读模型建议

以下查询建议单独做读模型或汇总表，不要直接压主交易表：

- 销售/采购执行进度看板  
- 客户欠款排行  
- 商品出入库趋势  
- 审批超时列表  
- 库存预警与滞销分析  

建议命名示例：

- `rm_sales_order_progress`
- `rm_purchase_order_progress`
- `rm_customer_ar_summary`
- `rm_stock_warning`

---

## 8. 首期不建议直接做的数据库设计

- 不建议首期做“万能单据主表 + N 个子类型表”的极端抽象。  
- 不建议首期强制每张表带 `tenant_id` 并做复杂 SaaS 多租户隔离。  
- 不建议首期引入大量 EAV 模型替代正常关系建模。  
- 不建议首期让审批、通知、AI 直接写核心交易事实表。  
- 不建议首期围绕报表需求过度反向塑造交易表。  

---

## 9. 落地顺序建议

1. 先定主数据与交易头/行表。  
2. 再定库存事务与余额模型。  
3. 再定结算与核销模型。  
4. 再补审批、审计、通知、扩展表。  
5. 最后按查询热点补索引、读模型与统计宽表。  

---

## 10. 结论

数据库设计的核心不是“抽象得多优雅”，而是：

- 交易事实能否表达清楚；
- 库存与金额能否稳定一致；
- 查询热点能否被明确建模；
- 扩展字段是否被约束在合理边界内。

只要这四点成立，后续再做视图配置、自动化、AI 辅助都会顺很多。
