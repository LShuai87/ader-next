# 前端状态与数据流约定（views、composables、stores、services，V1.0）

**定位：** 固化本 ERP 系统在 Vue 3 + PrimeVue 前端工程中的状态组织方式、数据流路径和职责边界，明确 `views / composables / stores / services` 四层在页面实现中的分工。  
**适用范围：** 所有桌面端 ERP 页面、模块级页面、全局壳层、页面区块、业务组件，以及后续 AI 生成的前端状态管理与数据请求代码。  
**上位文档：** `07-PrimeVue AppShell 与布局组件实现约定（V1.0）.md`、`08-ERP 页面交互与反馈规范（Toast、Message、ConfirmDialog、Empty State、Loading State，V1.0）.md`、`09-前端目录与组件分层约定（layouts、shells、page-blocks、business-components，V1.0）.md`、`10-基础 UI 组合块约定（EmptyStateBlock、LoadingBlock、StatusSummary、ActionToolbar，V1.0）.md`。  
**目标：** 让页面的数据加载、状态管理、请求调用、全局共享与页面反馈形成一套稳定、可复用、可扩展、可被 AI 正确理解的实现规则，避免项目后期出现“页面乱拉接口、store 乱存状态、组件乱做副作用”的失控局面。

---

## 1. 文档目标

本文档重点回答以下问题：

1. 页面数据应该由谁发起、谁持有、谁渲染。  
2. `views`、`composables`、`stores`、`services` 四层各自承担什么职责。  
3. 什么状态该放本地，什么状态该放全局，什么状态不该进 store。  
4. 数据请求、错误反馈、空态、加载态应该如何贯通。  
5. AI 在生成前端页面和逻辑时，应遵守哪些硬边界。  

---

## 2. 总体设计思想

本项目的状态与数据流设计，不追求“所有状态都进状态管理”，而强调“按生命周期和共享范围分层管理”。

### 2.1 页面是装配层，不是数据垃圾场

页面 `views` 是最终装配层，负责：

- 接收路由上下文  
- 组装页面区块与业务组件  
- 调用页面级 composables  
- 决定当前页面呈现什么状态  

但页面不应变成：

- 所有请求逻辑堆积点  
- 所有表单逻辑堆积点  
- 所有 watch 和副作用堆积点  

### 2.2 composables 是默认的一线状态承载层

在本项目中，大多数页面状态和模块内状态，优先进入 composables，而不是一开始就进入 store。

原因是：

- 当前系统复杂度可控  
- 很多状态只服务单页或单模块  
- 过早全局化会增加耦合和维护成本  

统一原则：

- **页面内可闭合的状态，优先放在页面 composable。**  
- **跨多个页面共享、且生命周期较长的状态，再考虑 store。**  
- **纯请求访问逻辑进入 services。**  

### 2.3 store 只解决“共享且持续”的状态

`stores` 不是“哪里不好放就放这里”的兜底仓库。

它只适合承载：

- 全局共享状态  
- 会被多个路由复用的长期状态  
- 壳层和应用级状态  
- 明确需要缓存和跨页面同步的状态  

它不适合承载：

- 当前页面临时表单展开状态  
- 某个弹窗是否打开  
- 单页筛选栏临时值  
- 某次详情页的瞬时请求数据  

### 2.4 services 是访问后端和外部能力的边界层

`services` 负责：

- 调用后端接口  
- 统一请求封装  
- 统一错误转换或契约映射  
- 为上层返回结构稳定的数据结果  

它不负责：

- 直接弹 Toast  
- 直接打开 Dialog  
- 直接修改页面 UI 状态  
- 持有组件实例和 DOM  

### 2.5 数据流默认单向

本项目推荐的默认数据流为：

```text
Route / User Action
  -> View
  -> Page Composable
  -> Service
  -> Backend API
  -> Service Result
  -> Composable State
  -> View Mapping
  -> Page Blocks / Business Components
```

全局共享场景下允许：

```text
View / Composable
  -> Store
  -> Service
  -> Store State
  -> View / Shell
```

核心原则是：

- 数据自上而下传递  
- 事件自下而上传递  
- 副作用集中在 composables / stores，而不是散落在组件模板中  

---

## 3. 状态分类模型

在设计状态归属前，先统一状态分类。

### 3.1 页面瞬时状态

典型例子：

- 当前 tab  
- 当前展开折叠面板  
- 当前表格选中行  
- 当前弹窗开关  
- 当前表单 dirty 状态  
- 当前页关键字输入中间值  

推荐归属：

- 页面内 `ref / computed`  
- 页面级 composable  

不推荐放入：

- 全局 store  

### 3.2 页面数据状态

典型例子：

- 列表页数据集  
- 详情页对象数据  
- 分页、排序、筛选后的结果  
- 页面级加载中、空态、错误态  

推荐归属：

- 页面级 composable  

一般不推荐放入：

- 全局 store，除非多个页面或多个页签需要长期共享  

### 3.3 模块共享状态

典型例子：

- 当前业务域共享的筛选上下文  
- 跨多个模块页签共用的主对象上下文  
- 模块级缓存的字典或引用数据  

推荐归属：

- 优先模块级 composable  
- 确有长期共享和同步需求时，再进入 store  

### 3.4 全局应用状态

典型例子：

- 登录用户信息  
- 权限能力  
- 当前组织 / 租户 / 工作空间  
- 顶栏通知数量  
- 侧边导航折叠状态  
- 主题与偏好设置  

推荐归属：

- 全局 `stores/`  

### 3.5 纯派生状态

典型例子：

- 当前按钮是否可点击  
- 当前列表是否显示空态  
- 当前页面标题副标题  
- 当前对象是否处于可编辑状态  

推荐归属：

- `computed`  

不推荐：

- 用 `watch` 把派生值回写成另一份状态  

---

## 4. 推荐目录骨架

结合当前前端基线，推荐目录如下：

```text
src/
  app/
  router/
  shells/
  page-blocks/
  business-components/
  composables/
    app/
      useAppToast.ts
      useConfirmAction.ts
      usePageFeedback.ts
    shared/
      useAsyncTask.ts
      usePagination.ts
      useSelection.ts
      useRouteQuerySync.ts
  stores/
    app.store.ts
    auth.store.ts
    workspace.store.ts
    preference.store.ts
  services/
    http/
      http-client.ts
      http-types.ts
    master-data/
      dictionary.service.ts
  modules/
    sales/
      views/
        SalesOrderListView.vue
        SalesOrderDetailView.vue
      composables/
        useSalesOrderListPage.ts
        useSalesOrderFilters.ts
        useSalesOrderActions.ts
        useSalesOrderForm.ts
      services/
        sales-order.service.ts
      components/
      types/
        sales-order.ts
        sales-order-query.ts
```

### 4.1 目录角色说明

- `views/`：路由页面与最终装配层  
- `composables/`：状态、交互、流程、请求组合逻辑  
- `stores/`：全局或长期共享状态  
- `services/`：请求访问和外部能力边界层  
- `types/`：前端契约与领域类型  

### 4.2 关于全局与模块的分层

推荐原则：

- 全局可复用能力进 `src/composables/`、`src/services/`、`src/stores/`  
- 模块专有能力进 `src/modules/<domain>/composables/`、`src/modules/<domain>/services/`、`src/modules/<domain>/types/`  
- 不要一开始把所有东西上提到全局  

---

## 5. `views` 约定

## 5.1 定位

`views` 是路由页面层，是前端页面最终装配器。

它的职责是：

- 接收路由参数与 query  
- 做页面级权限判断  
- 初始化页面 composables  
- 组合 `shells / page-blocks / business-components`  
- 把 composable 的状态映射成页面展示结果  

### 5.2 `views` 应该做什么

适合写在 `views` 中的内容：

- `useRoute()`、`useRouter()` 入口处理  
- 页面标题、面包屑配置  
- 页面主 composable 的初始化  
- 页面布局组合  
- 页面级事件编排，例如保存后返回列表、切 tab、跳详情  

### 5.3 `views` 不应该做什么

不适合长期堆在 `views` 中的内容：

- 大段请求逻辑  
- 大段字段校验规则  
- 大段表格筛选 / 选择 / 批量操作逻辑  
- 大量与 UI 无关的状态转换代码  
- 多个请求之间复杂联动的实现细节  

这些应下沉到 composables。

### 5.4 页面层实现原则

- 页面保持“薄”而清晰。  
- 页面只承担装配和编排，不承担所有逻辑。  
- 页面把状态映射成 `LoadingBlock / EmptyStateBlock / Message / DataTable` 等具体表现。  
- 页面避免直接把原始 API 结果散落传递给多个子组件。  

---

## 6. `composables` 约定

## 6.1 定位

`composables` 是本项目默认的一线状态与交互逻辑承载层。

它负责：

- 页面数据加载  
- 请求状态管理  
- 筛选 / 分页 / 排序 / 选择逻辑  
- 表单状态和提交流程  
- 多个服务调用之间的轻量编排  
- 页面反馈状态映射  

### 6.2 为什么 composables 优先于 store

因为在复杂度可控的 ERP 系统早期，大多数状态具有以下特点：

- 生命周期只在当前页面  
- 共享范围不大  
- 页面切换后即可释放  
- 并不需要全局响应  

因此优先使用 composables，能带来：

- 更低耦合  
- 更清晰边界  
- 更低全局心智负担  
- 更容易被 AI 正确生成和维护  

### 6.3 composable 分类建议

建议按职责拆分，而不是做一个超大 `usePageState()`：

- `useXxxListPage()`：列表页主状态与主流程  
- `useXxxDetailPage()`：详情页主状态与主流程  
- `useXxxFilters()`：筛选条件与 query 同步  
- `useXxxSelection()`：表格选中与批量操作对象管理  
- `useXxxActions()`：页面级主动作和次动作  
- `useXxxForm()`：表单 model、校验、提交、重置  

### 6.4 composable 应做什么

适合放入 composable：

- `loadList()`、`loadDetail()`  
- `applyFilters()`、`resetFilters()`  
- `submitForm()`、`saveDraft()`  
- `selectedRows`、`pagination`、`sortState`  
- `isLoading`、`isSubmitting`、`isEmpty`、`errorMessage`  

### 6.5 composable 不应做什么

不适合放入 composable：

- 大量硬编码页面文案模板  
- 直接操作组件实例 DOM  
- 直接持有全应用共享状态但又不抽到 store  
- 完整的接口 SDK 层实现  

### 6.6 composable 实现原则

- 公开状态尽量结构化且命名清晰。  
- 派生状态优先 `computed`。  
- 副作用优先集中在明确的方法和少量必要的 `watch`。  
- 不把所有状态塞进一个大 `reactive` 黑盒。  
- 与 Vue 最佳实践一致，优先使用 `ref`、`computed`、显式方法。  

### 6.7 与反馈系统的关系

composable 里可以产出标准化反馈状态，例如：

- `isLoading`  
- `isInitialLoading`  
- `isEmpty`  
- `error`  
- `canRetry`  
- `submitSuccess`  

但最终显示成：

- `Toast`  
- `Message`  
- `EmptyStateBlock`  
- `LoadingBlock`  

由页面或专用反馈 composable 决定。

---

## 7. `stores` 约定

## 7.1 定位

本项目如使用状态管理，统一推荐以 Pinia 为标准 store 方案。

`stores` 只用于：

- 全局共享状态  
- 长生命周期状态  
- 跨页面同步状态  
- 壳层级应用状态  

### 7.2 适合进入 store 的状态

推荐场景：

- `auth.store.ts`：用户、权限、登录态  
- `workspace.store.ts`：当前组织、租户、工作空间  
- `app.store.ts`：侧边栏折叠、顶栏状态、全局壳层状态  
- `preference.store.ts`：主题、密度、个人偏好  
- 少量跨多个模块共享且更新频率低的字典缓存  

### 7.3 不适合进入 store 的状态

不推荐放入 store：

- 单个列表页的分页和筛选  
- 当前详情页的局部 tab 切换  
- 当前弹窗开关  
- 当前表格选中行  
- 当前一次表单编辑草稿  
- 仅当前页面使用的 loading / empty / error 状态  

### 7.4 store 实现原则

- 一个 store 对应一类稳定共享上下文。  
- store 不承载页面专属临时状态。  
- store actions 可以调用 services。  
- store 不直接依赖 Vue 组件。  
- store 不负责弹 Toast 和操作 Dialog。  

### 7.5 何时从 composable 升级到 store

只有同时满足以下特征时，才建议升级：

- 被多个页面反复使用  
- 页面离开后仍需保留  
- 多个区域需要同步观察其变化  
- 具有明确共享语义，而不是单页临时状态  

### 7.6 store 命名建议

推荐：

- 文件：`auth.store.ts`、`workspace.store.ts`  
- 导出：`useAuthStore()`、`useWorkspaceStore()`  

不推荐：

- `commonStore.ts`  
- `globalState.ts`  
- `dataCenterStore.ts` 这种边界模糊的大仓库  

---

## 8. `services` 约定

## 8.1 定位

`services` 是接口访问与外部依赖边界层。

它负责：

- HTTP 请求调用  
- 请求参数与响应结构的收敛  
- 与后端契约相关的转换  
- 为上层提供稳定的函数接口  

### 8.2 推荐层次

建议拆成两层：

```text
services/
  http/
    http-client.ts
    http-types.ts

modules/<domain>/services/
  sales-order.service.ts
  customer.service.ts
```

说明：

- `http-client.ts`：统一请求客户端  
- `*.service.ts`：业务域接口函数封装  

### 8.3 service 应做什么

适合写在 service 中：

- `getSalesOrderList(params)`  
- `getSalesOrderDetail(id)`  
- `createSalesOrder(payload)`  
- `updateSalesOrder(id, payload)`  
- `deleteSalesOrder(id)`  
- 把后端分页结果统一映射为前端约定格式  

### 8.4 service 不应做什么

不适合写在 service 中：

- `toast.add(...)`  
- `confirm.require(...)`  
- `router.push(...)`  
- 操作页面 loading / dialog 开关  
- 直接依赖页面组件 props  

### 8.5 service 返回值原则

推荐：

- 返回结构稳定、类型明确的数据  
- 必要时做契约收敛，避免每个页面自己解释后端字段  
- 对异常做统一抛出或统一转换，不在每个页面做重复 if-else  

不推荐：

- 服务层返回结构极度原始且不稳定  
- 每个页面都自己解释分页字段和状态字段  
- 把错误字符串拼接逻辑散落到每个调用者中  

---

## 9. 推荐依赖方向

本项目推荐依赖方向如下：

```text
views
  -> composables
  -> stores
  -> services

composables
  -> services
  -> stores
  -> utils / types

stores
  -> services
  -> types

services
  -> http-client
  -> types
```

### 9.1 关键规则

- `views` 可以依赖 `composables`、`stores`、页面组件。  
- `composables` 可以依赖 `services` 和少量 `stores`。  
- `stores` 可以依赖 `services`，但不依赖页面组件。  
- `services` 不依赖 `views`、组件、Toast、Dialog。  
- `page-blocks` 和 `business-components` 默认不直接依赖 `services`。  

### 9.2 默认装配关系

推荐装配关系：

```text
View
  ├─ usePageComposable()
  ├─ useAppStore() / useWorkspaceStore()
  ├─ <PageHeader />
  ├─ <ActionToolbar />
  ├─ <LoadingBlock /> / <EmptyStateBlock />
  └─ <BusinessComponents />
```

---

## 10. 常见页面场景的归属建议

## 10.1 列表页

推荐归属：

- 列表数据：页面 composable  
- 分页 / 排序 / 筛选：页面 composable  
- URL query 同步：页面 composable 或通用 composable  
- 批量选择：页面 composable  
- 全局用户偏好列显示：store 或 preference store  

### 10.2 详情页

推荐归属：

- 主对象加载：页面 composable  
- 子区块加载：子 composable 或页面 composable  
- 页面级主动作：页面 composable  
- 顶部摘要映射：页面 `computed` 或 page-block props 映射  

### 10.3 表单页

推荐归属：

- 表单 model：`useXxxForm()`  
- 校验：`useXxxForm()`  
- 提交逻辑：`useXxxForm()` 调用 service  
- 提交成功后的跳转和 Toast：页面编排层或反馈 composable  

### 10.4 壳层级页面

推荐归属：

- 当前业务域导航状态：store  
- 当前工作空间：store  
- 全局搜索入口状态：shell composable 或 app store  
- 通知红点数量：store + service  

---

## 11. Vue 实现基线

基于 `vue-best-practices`，本项目在状态实现层继续统一采用以下约定。

### 11.1 Composition API 基线

- 使用 Vue 3 Composition API。  
- 组件统一使用 `<script setup lang="ts">`。  
- 逻辑复用优先 composables，不使用 mixin。  

### 11.2 派生状态优先 `computed`

凡是由已有状态推导而来的值，优先使用 `computed`，例如：

- `canSubmit`  
- `showEmptyState`  
- `showSkeleton`  
- `selectedCountLabel`  

不推荐用 `watch` 再维护一份重复状态。

### 11.3 `watch` 只用于副作用

`watch` 适合处理：

- 路由 query 同步  
- 条件变化后重新拉数  
- 自动保存草稿  
- 与外部系统或浏览器 API 同步  

不适合：

- 仅为了计算另一个派生值  
- 在多个 watch 中相互触发形成链式混乱  

### 11.4 状态结构尽量显式

推荐：

- 用清晰的 `ref` 表达关键状态  
- 用命名良好的方法表达状态变化  
- 用独立 composable 表达一个清晰职责块  

不推荐：

- 一个超大 `reactive` 对象承载全部页面状态  
- 多层嵌套对象随意传递和解构  

---

## 12. 反馈与数据流的衔接规则

状态与反馈必须打通，但不能把反馈实现散落到每层。

### 12.1 service 层

- 负责抛出错误或返回统一结果  
- 不直接决定 UI 呈现  

### 12.2 composable 层

- 负责把结果映射为 `isLoading / isEmpty / error / canRetry` 等标准状态  
- 负责暴露 `reload()`、`submit()`、`remove()` 等动作  

### 12.3 view 层

- 决定显示 `LoadingBlock`、`EmptyStateBlock`、`Message` 还是业务内容  
- 决定什么时候触发 `Toast`、`ConfirmDialog`  

统一原则：

- **错误从底层向上抛，展示在上层统一决策。**  
- **动作在上层编排，底层提供能力。**  

---

## 13. 决策表：状态该放哪里

| 场景 | 推荐位置 | 原因 |
| --- | --- | --- |
| 当前列表页筛选条件 | 页面 composable | 生命周期短，页面内闭合 |
| 当前列表页选中行 | 页面 composable | 只影响当前表格与批量操作 |
| 当前弹窗是否打开 | 页面 `ref` / composable | 页面级瞬时状态 |
| 登录用户与权限 | store | 全局共享、长生命周期 |
| 当前组织 / 工作空间 | store | 全局壳层依赖 |
| 当前详情页对象数据 | 页面 composable | 页面离开后通常可释放 |
| 全局主题与密度偏好 | store | 多页面共享，需持久化 |
| 通用字典缓存 | store 或缓存 service | 复用高、更新频率低 |
| 导出任务局部进度 | composable | 页内状态更合适 |
| Toast 弹出状态 | 不显式存 store | 由统一反馈能力触发即可 |

---

## 14. AI 生成前端状态代码时的硬边界

当 AI 为本项目生成页面逻辑时，必须遵守：

- 不默认把所有请求和状态都塞进 Pinia store。  
- 不在页面组件里直接堆满请求、校验、批量操作、弹窗、筛选、分页全部逻辑。  
- 不让 service 直接依赖 Toast、Dialog、Router。  
- 不让 `business-components` 默认自行拉取后端数据。  
- 不用 `watch` 维护大量重复派生状态。  
- 不通过一个巨型 `usePageState()` 模糊多个职责。  
- 不把仅当前页面使用的临时状态提升为全局共享状态。  
- 不在没有必要的情况下引入复杂状态流范式。  

---

## 15. 推荐落地顺序

如果后续进入实现阶段，建议按以下顺序落地：

1. `services/http/http-client.ts` 统一请求客户端  
2. `useAppToast()`、`useConfirmAction()`、`usePageFeedback()` 统一反馈 composables  
3. 列表页页面级 composable 模板，例如 `useXxxListPage()`  
4. 表单页页面级 composable 模板，例如 `useXxxForm()`  
5. 全局 store：`auth.store.ts`、`workspace.store.ts`、`preference.store.ts`  

这样可以先把最关键的边界定住，再往页面模板铺开。

---

## 16. 本文档在项目中的作用

本文档补齐了前端工程中“状态放哪里、数据怎么流、请求由谁发、反馈由谁决定”的核心边界，作用如下：

- 让页面装配层、状态层、共享层、服务层职责清晰化  
- 让 `views / composables / stores / services` 不再相互越界  
- 让后续列表页模板、详情页模板、表单模板有统一数据流基线  
- 为 AI 自动生成 Vue 页面逻辑、Pinia store、service 封装提供稳定准则  

建议下一步继续补：

1. **列表页标准模板约定（List Page Template，V1.0）**  
2. **详情页标准模板约定（Detail Page Template，V1.0）**  
3. **报表页标准模板约定（Report Page Template，V1.0）**
