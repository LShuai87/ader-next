# 前端目录与组件分层约定（layouts、shells、page-blocks、business-components，V1.0）

**定位：** 固化本 ERP 系统在 Vue 3 + PrimeVue 前端工程中的目录组织与组件分层规则，明确 `layouts / shells / page-blocks / business-components` 四层职责边界，避免项目进入实现阶段后出现“所有东西都堆进 components 目录”的失控状态。  
**适用范围：** 所有桌面端 ERP 前端页面、布局组件、通用页面区块、业务组件、模块页面以及后续 AI 生成的新增前端代码。  
**上位文档：** `05-PrimeVue 项目主题与 Design Tokens 规范（Aura，V1.0）.md`、`06-ERP 页面级组件视觉规范（Button、DataTable、Form、Dialog、Tag，V1.0）.md`、`07-PrimeVue AppShell 与布局组件实现约定（V1.0）.md`、`08-ERP 页面交互与反馈规范（Toast、Message、ConfirmDialog、Empty State、Loading State，V1.0）.md`。  
**目标：** 让产品、设计、前端和 AI 对“一个组件应该放在哪里、承担什么职责、可以依赖谁、不能耦合什么”形成统一认知。

---

## 1. 文档目标

本文档重点回答以下问题：

1. 前端目录应该如何分层，而不是只有一个大而混乱的 `components`。  
2. `layouts`、`shells`、`page-blocks`、`business-components` 四层各自解决什么问题。  
3. 页面、组件、状态、服务应该如何按职责归位。  
4. 新增组件时，如何判断它属于哪一层。  
5. AI 在生成前端代码时，应该遵守哪些硬边界。  

---

## 2. 总体设计思想

本项目的前端结构不是按“组件大小”分层，而是按“职责边界”分层。

### 2.1 结构、壳层、页面区块、业务表达分开

- `layouts` 负责结构骨架。  
- `shells` 负责应用级和页面级壳层。  
- `page-blocks` 负责高频页面组合块。  
- `business-components` 负责业务语义表达。  

这样做的目的，是让页面结构复用、业务语义复用、视觉表达复用，不互相污染。

### 2.2 先本地收敛，再上提共享

不是所有组件一开始都应该进入共享目录。

统一原则：

- **仅当前页面使用的组件，优先就近放在模块页面内。**  
- **同一业务域多个页面复用后，再考虑上提到模块级。**  
- **跨业务域仍成立、且具备稳定语义时，再上提到全局 `page-blocks` 或 `business-components`。**  

### 2.3 目录必须显式表达层级，不保留“大杂烩组件目录”

本项目不建议长期保留如下目录形态：

- `src/components/common`
- `src/components/base`
- `src/components/shared`
- `src/components/misc`

这些目录在项目初期看似方便，后期通常会变成无法治理的堆积区。

### 2.4 Vue 实现基线

基于 `vue-best-practices`，本项目统一采用：

- Vue 3 Composition API  
- `<script setup lang="ts">`  
- Props / Emits 显式类型化  
- 状态复用优先走 composables，不用 Options API 混搭  
- 组件之间优先通过 `props + emits + slots` 协作，而不是依赖父子 `ref` 穿透控制  

---

## 3. 推荐前端目录骨架

建议在前端项目中采用如下目录结构：

```text
src/
  app/
    App.vue
    providers/
    plugins/
  router/
  themes/
  layouts/
  shells/
    app/
    navigation/
    page/
  page-blocks/
    table/
    detail/
    form/
    summary/
    feedback/
    toolbar/
  business-components/
    master-data/
    sales/
    purchase/
    inventory/
    finance/
  modules/
    sales/
      views/
      components/
      composables/
      services/
      types/
    purchase/
      views/
      components/
      composables/
      services/
      types/
  composables/
  stores/
  services/
  types/
  utils/
```

### 3.1 目录角色说明

- `layouts/`：纯结构型布局组件。  
- `shells/`：应用壳层、导航壳层、页面头部与筛选壳层。  
- `page-blocks/`：列表区块、摘要区块、空态区块、工具条区块等页面组合件。  
- `business-components/`：跨页面可复用的业务语义组件。  
- `modules/`：按业务域组织页面、模块私有组件、私有 composables 和服务。  
- `composables/`：跨模块通用的前端状态与交互逻辑。  
- `services/`：通用服务、请求封装、跨模块基础访问能力。  

### 3.2 关于 `modules/<domain>/components`

`modules/<domain>/components` 并不与 `business-components/` 冲突，两者职责不同：

- `modules/<domain>/components`：模块私有组件，只服务该业务域。  
- `business-components/`：已经沉淀为跨页面或跨模块可复用的业务组件。  

也就是说：

- **先在模块内沉淀。**  
- **稳定后再升级为全局业务组件。**  

---

## 4. 四层核心分工

| 层级 | 核心职责 | 典型内容 | 可以依赖 | 不应承担 |
| --- | --- | --- | --- | --- |
| `layouts` | 定义结构骨架与响应式区域 | 双栏布局、内容区布局、表单区布局 | 基础样式、插槽、少量布局状态 | 业务接口、导航数据、领域逻辑 |
| `shells` | 定义应用壳层与页面框架 | `AppShell`、`TopNav`、`SideNav`、`PageHeader`、`FilterBar` | `layouts`、路由、全局状态、反馈能力 | 具体业务字段、业务卡片、业务 CRUD |
| `page-blocks` | 定义高频页面组合块 | 列表工具条、摘要区块、空态块、加载块、详情摘要块 | `layouts`、基础 UI、通用 composables | 全局导航、模块业务概念 |
| `business-components` | 定义业务语义与领域表达 | 客户选择器、订单状态标签、库存预警卡、供应商信息卡 | `page-blocks`、基础 UI、模块 types / composables | 应用壳层、主导航、全局页面骨架 |

---

## 5. `layouts` 约定

## 5.1 定位

`layouts` 是纯结构层，重点解决“页面怎么分区、内容怎么排列、响应式时如何变化”。

它回答的是：

- 左右栏怎么分。  
- 内容区是否定宽。  
- 表单区是单列还是双列。  
- 详情页摘要区与侧边信息区怎么排。  

### 5.2 应放入 `layouts` 的内容

适合放入：

- `MainContentLayout.vue`  
- `TwoPaneLayout.vue`  
- `DetailAsideLayout.vue`  
- `SectionGridLayout.vue`  
- `CenteredContentLayout.vue`  

### 5.3 不应放入 `layouts` 的内容

不适合放入：

- 一级导航和侧边菜单逻辑  
- 面包屑和页面标题文案  
- 业务表格列定义  
- 表单字段校验规则  
- API 调用和业务请求状态  

### 5.4 实现规则

- 文件命名统一以 `Layout` 结尾。  
- 以 `slots` 和少量结构性 props 为主，不耦合业务数据结构。  
- 不直接请求后端数据。  
- 不直接依赖业务 store。  
- 不感知具体业务模块名。  

---

## 6. `shells` 约定

## 6.1 定位

`shells` 是壳层组件，负责把应用级和页面级公共框架固定下来。

它解决的是：

- 顶部导航怎么组织。  
- 当前业务域侧边导航如何呈现。  
- 页面标题、面包屑、主操作区如何统一。  
- 列表页筛选栏如何保持一致。  
- 全局 Toast、Dialog、Drawer 等挂载在什么位置。  

### 6.2 推荐目录拆分

建议将 `shells/` 再细分为：

```text
shells/
  app/
    AppShell.vue
  navigation/
    TopNav.vue
    SideNav.vue
    DomainSwitcher.vue
    GlobalSearchEntry.vue
  page/
    PageHeader.vue
    FilterBar.vue
    PageContainer.vue
```

### 6.3 应放入 `shells` 的内容

适合放入：

- `AppShell.vue`  
- `TopNav.vue`  
- `SideNav.vue`  
- `PageHeader.vue`  
- `FilterBar.vue`  
- 与壳层直接相关的搜索入口、通知入口、收藏入口、用户入口  

### 6.4 不应放入 `shells` 的内容

不适合放入：

- 客户、订单、库存等业务组件  
- 具体业务表单区块  
- 业务统计卡片  
- 领域状态标签和领域筛选逻辑  
- 模块专有数据拉取与复杂业务编排  

### 6.5 实现规则

- `shells` 可以依赖路由、权限、导航配置和全局反馈能力。  
- `shells` 可以组合 `layouts`，但不直接依赖 `business-components`。  
- `shells` 处理结构、承载和交互入口，不负责业务语义渲染。  
- 壳层组件内若出现明确业务名词，通常说明分层已经开始污染。  

---

## 7. `page-blocks` 约定

## 7.1 定位

`page-blocks` 是页面层可复用组合块，处于“纯壳层”和“纯业务组件”之间。

它主要解决：

- 列表页上方操作区如何统一。  
- 空态、加载态、状态摘要块如何标准化。  
- 详情页常见元信息块、操作摘要块如何复用。  
- 表单页区块化表达如何稳定落地。  

### 7.2 适合沉淀为 `page-blocks` 的组件

例如：

- `ActionToolbar.vue`  
- `StatusSummary.vue`  
- `EmptyStateBlock.vue`  
- `LoadingBlock.vue`  
- `ListToolbarBlock.vue`  
- `FilterSummaryBar.vue`  
- `DetailMetaBlock.vue`  
- `FormSectionBlock.vue`  

### 7.3 `page-blocks` 的边界

`page-blocks` 的特点是：

- 有较强页面结构意义  
- 有一定复用价值  
- 具备稳定的可视模式  
- 但不绑定具体业务对象  

例如：

- “状态摘要卡”可以做成 `page-blocks`。  
- “销售订单状态摘要卡”如果依赖销售订单的专属字段和业务规则，则应进入 `business-components`。  

### 7.4 实现规则

- 优先通过 `props + slots + emits` 设计接口。  
- 不直接绑定路由结构。  
- 不直接绑定主导航结构。  
- 不直接发起强业务语义的 API 请求。  
- 不依赖具体业务域命名，除非组件应下沉到业务层。  

### 7.5 命名建议

建议使用如下后缀：

- `Block`  
- `Section`  
- `Panel`  
- `Card`  
- `Toolbar`  
- `Summary`  

不建议使用：

- `CommonThing.vue`  
- `BaseArea.vue`  
- `WidgetA.vue`  

---

## 8. `business-components` 约定

## 8.1 定位

`business-components` 是业务语义层，承载“领域对象如何在界面中被表达”。

这一层允许出现明确业务名词，例如：

- 客户  
- 供应商  
- 销售订单  
- 采购单  
- 库存预警  
- 应收状态  

### 8.2 适合放入 `business-components` 的组件

例如：

- `CustomerQuickViewCard.vue`  
- `SupplierPicker.vue`  
- `SalesOrderStatusTag.vue`  
- `InventoryRiskPanel.vue`  
- `PurchaseOrderFormSection.vue`  
- `ReceivableAgingSummary.vue`  

### 8.3 `business-components` 的边界

它应负责：

- 业务字段的组织与呈现  
- 业务状态的视觉表达  
- 业务对象的选择、摘要、对比、标签化  
- 与领域模型相关的局部交互  

它不应负责：

- 整个页面壳层  
- 全局导航  
- 页面级路由切换编排  
- 整个列表页模板  

### 8.4 与模块私有组件的关系

如果某个业务组件：

- 只在销售模块内部使用  
- 没有跨模块复用价值  
- 还在快速变化中  

则优先放在：

```text
src/modules/sales/components/
```

只有当它已经稳定，且具备跨页面或跨模块复用价值时，才进入：

```text
src/business-components/sales/
```

### 8.5 实现规则

- 可以组合 `page-blocks` 与基础 UI。  
- 可以使用模块 `types`、模块 `composables`、模块 `services`。  
- 业务副作用和请求过程，优先沉到 composables / services，而不是堆在模板组件中。  
- 组件文件命名使用明确业务名词，不使用含糊缩写。  

---

## 9. 依赖方向与装配原则

本项目推荐的依赖方向如下：

```text
layouts
  ↑
shells

layouts
  ↑
page-blocks
  ↑
business-components

views / module pages
  ├─ compose shells
  ├─ compose page-blocks
  └─ compose business-components
```

### 9.1 关键规则

- `layouts` 不依赖业务层。  
- `shells` 不依赖 `business-components`。  
- `page-blocks` 不依赖 `shells`。  
- `business-components` 不反向依赖 `shells`。  
- 最终页面由 `views` 或 `modules/<domain>/views` 完成装配。  

### 9.2 页面层应承担什么

页面层是最终装配层，适合承担：

- 路由参数处理  
- 页面级数据加载  
- 页面级权限判断  
- 多个区块之间的数据编排  
- 页面级交互流程控制  

不建议把这些职责提前塞进 `shells` 或 `page-blocks`。

---

## 10. 新增组件时的判断准则

新增一个组件前，按以下顺序判断：

### 10.1 如果它解决的是“结构排布”问题

放入：`layouts/`

例如：

- 双栏页面布局  
- 摘要区 + 明细区布局  
- 表单网格布局  

### 10.2 如果它解决的是“壳层承载”问题

放入：`shells/`

例如：

- 顶栏导航  
- 当前业务域侧边栏  
- 页面头部  
- 列表页筛选栏  

### 10.3 如果它解决的是“高频页面模式复用”问题

放入：`page-blocks/`

例如：

- 空态区块  
- 加载区块  
- 操作工具条  
- 通用状态摘要区  

### 10.4 如果它解决的是“业务对象表达”问题

放入：`business-components/` 或模块私有 `components/`

例如：

- 客户选择器  
- 供应商信息卡  
- 销售订单状态标签  
- 库存预警面板  

### 10.5 如果它只服务一个页面

不要急着共享，优先就近放在该页面所属模块中。

---

## 11. 命名与实现规范

## 11.1 文件命名

- Vue SFC 文件统一使用 PascalCase。  
- `layouts` 统一以 `Layout` 结尾。  
- `page-blocks` 优先使用 `Block / Section / Panel / Toolbar / Summary / Card`。  
- `business-components` 使用明确业务名词 + 表达形式。  

例如：

- `DetailAsideLayout.vue`  
- `PageHeader.vue`  
- `EmptyStateBlock.vue`  
- `SalesOrderStatusTag.vue`  

### 11.2 组件接口

- 公开接口优先 `props + emits + slots`。  
- 不建议通过暴露大量实例方法让父组件远程操控。  
- 复用逻辑进入 composables，不塞进 mixin 式黑盒。  

### 11.3 样式约束

- 不在组件内随意写死颜色值。  
- 样式优先遵守 `05-PrimeVue 项目主题与 Design Tokens 规范（Aura，V1.0）.md`。  
- 页面级组件视觉优先遵守 `06-ERP 页面级组件视觉规范（Button、DataTable、Form、Dialog、Tag，V1.0）.md`。  

---

## 12. 典型组件归位示例

| 需求 | 推荐归属 | 推荐位置 |
| --- | --- | --- |
| 应用总壳层 | `shells` | `src/shells/app/AppShell.vue` |
| 顶部导航栏 | `shells` | `src/shells/navigation/TopNav.vue` |
| 当前模块侧边导航 | `shells` | `src/shells/navigation/SideNav.vue` |
| 页面头部 | `shells` | `src/shells/page/PageHeader.vue` |
| 列表筛选栏 | `shells` | `src/shells/page/FilterBar.vue` |
| 双栏详情结构 | `layouts` | `src/layouts/DetailAsideLayout.vue` |
| 通用空态区块 | `page-blocks` | `src/page-blocks/feedback/EmptyStateBlock.vue` |
| 通用加载区块 | `page-blocks` | `src/page-blocks/feedback/LoadingBlock.vue` |
| 通用状态摘要区 | `page-blocks` | `src/page-blocks/summary/StatusSummary.vue` |
| 列表工具条 | `page-blocks` | `src/page-blocks/toolbar/ActionToolbar.vue` |
| 客户选择器 | `business-components` | `src/business-components/master-data/CustomerPicker.vue` |
| 销售订单状态标签 | `business-components` | `src/business-components/sales/SalesOrderStatusTag.vue` |
| 采购单表单区块 | `business-components` 或模块私有组件 | `src/modules/purchase/components/PurchaseOrderFormSection.vue` |

---

## 13. AI 生成前端代码时的硬边界

当 AI 为本项目新增前端代码时，必须遵守：

- 不默认创建 `src/components/` 作为兜底垃圾桶目录。  
- 不把 `AppShell`、`TopNav`、`SideNav` 等壳层写进业务模块目录。  
- 不把销售、采购、库存等业务组件放进 `layouts` 或 `shells`。  
- 不让 `shells` 直接承担具体业务接口请求和业务状态计算。  
- 不让 `page-blocks` 出现强耦合业务命名。  
- 不为仅单页使用的一次性组件过早上提到全局共享目录。  
- 不在组件层随意绕过主题令牌和视觉规范。  

---

## 14. 本文档在项目中的作用

本文档补齐了“前端工程分层”这一块空白，作用如下：

- 让页面布局文档真正能落到目录结构和组件结构。  
- 让 `AppShell`、页面区块和业务组件之间的职责边界清晰化。  
- 让 AI 在生成页面时有明确归位规则，而不是到处新建组件。  
- 为后续落地实际 Vue 目录结构、组件脚手架和模块开发规范提供稳定基线。  

建议下一步继续补：

1. **基础 UI 组合块约定（EmptyStateBlock / LoadingBlock / StatusSummary / ActionToolbar）**  
2. **前端状态与数据流约定（views / composables / stores / services）**
