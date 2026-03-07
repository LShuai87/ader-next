# 基础 UI 组合块约定（EmptyStateBlock、LoadingBlock、StatusSummary、ActionToolbar，V1.0）

**定位：** 固化本 ERP 系统在页面组合层的基础 UI 组合块标准，统一 `EmptyStateBlock / LoadingBlock / StatusSummary / ActionToolbar` 的职责、视觉结构、交互规则与落地方式。  
**适用范围：** 所有基于 Vue 3 + PrimeVue + Styled Mode + Aura 的 ERP 列表页、详情页、表单页、工作台页、报表页，以及后续 AI 生成的页面基础组合块。  
**上位文档：** `06-ERP 页面级组件视觉规范（Button、DataTable、Form、Dialog、Tag，V1.0）.md`、`07-PrimeVue AppShell 与布局组件实现约定（V1.0）.md`、`08-ERP 页面交互与反馈规范（Toast、Message、ConfirmDialog、Empty State、Loading State，V1.0）.md`、`09-前端目录与组件分层约定（layouts、shells、page-blocks、business-components，V1.0）.md`。  
**目标：** 让前端在进入实际开发时，不再为“空态怎么写、加载怎么占位、摘要卡长什么样、工具条怎么摆”反复临时设计，而是有一套可复用、可扩展、可被 AI 稳定生成的页面组合块规范。

---

## 1. 文档目标

本文档重点回答以下问题：

1. 什么样的页面能力应该抽成基础 UI 组合块。  
2. `EmptyStateBlock`、`LoadingBlock`、`StatusSummary`、`ActionToolbar` 各自承担什么职责。  
3. 这些组件在视觉、结构、交互和依赖关系上应遵守什么边界。  
4. 它们应该放在哪个目录层级，并如何与页面、业务组件协作。  
5. AI 在生成这些区块时，哪些模式可以做，哪些模式不能做。  

---

## 2. 总体设计思想

本项目的基础 UI 组合块，定位在 `page-blocks` 层，而不是基础原子组件层。

### 2.1 它们不是原子组件，而是页面可复用模式

这四类组合块的共同特征是：

- 已经超出单个 PrimeVue 组件能力  
- 有稳定的页面结构模式  
- 有明确的业务无关职责  
- 在多个页面和多个业务域中都会反复出现  

因此它们不属于：

- 纯样式令牌层  
- 单个基础组件层  
- 强业务语义组件层  

而是属于“页面模式复用层”。

### 2.2 统一块级语义，降低页面拼装成本

这四类组合块的目的，是把高频页面状态和操作区块抽象成稳定模式：

- 空态统一  
- 加载态统一  
- 摘要态统一  
- 操作区统一  

这样可以直接降低以下成本：

- 页面初次搭建成本  
- 多人协作时的风格漂移  
- AI 生成页面时的随机性  
- 后期重构页面时的替换成本  

### 2.3 块级组件优先组合 PrimeVue，而不是重新发明控件

这些区块应优先基于 PrimeVue 现有能力组合实现，例如：

- `Button`  
- `Tag`  
- `Message`  
- `Skeleton`  
- `ProgressSpinner`  
- `ProgressBar`  
- `Toolbar`  
- `IconField`  
- `InputText`  

统一原则：

- **组合优先。**  
- **主题令牌优先。**  
- **不造一个视觉和行为都脱离 PrimeVue 体系的新组件宇宙。**  

---

## 3. 目录归属与命名约定

基于 `09-前端目录与组件分层约定（layouts、shells、page-blocks、business-components，V1.0）.md`，本项目推荐如下目录结构：

```text
src/page-blocks/
  feedback/
    EmptyStateBlock.vue
    LoadingBlock.vue
  summary/
    StatusSummary.vue
    StatusMetricCard.vue
  toolbar/
    ActionToolbar.vue
    BulkActionBar.vue
```

### 3.1 归属原则

- `EmptyStateBlock`：`src/page-blocks/feedback/`  
- `LoadingBlock`：`src/page-blocks/feedback/`  
- `StatusSummary`：`src/page-blocks/summary/`  
- `ActionToolbar`：`src/page-blocks/toolbar/`  

### 3.2 命名原则

- 统一使用 PascalCase。  
- 块级页面组件优先使用 `Block / Summary / Toolbar / Card` 后缀。  
- 名称应表达页面职责，而不是视觉形容词。  

推荐：

- `EmptyStateBlock.vue`  
- `LoadingBlock.vue`  
- `StatusSummary.vue`  
- `ActionToolbar.vue`  

不推荐：

- `CommonArea.vue`  
- `PageWidget.vue`  
- `BlockA.vue`  
- `SimpleToolbar.vue`  

---

## 4. 四类基础组合块的职责边界

| 组件 | 核心职责 | 常见页面 | 可以包含 | 不应承担 |
| --- | --- | --- | --- | --- |
| `EmptyStateBlock` | 表达“当前无内容/无结果/无权限/加载失败”等空态或缺省态 | 列表页、详情子区块、工作台卡片 | 图标、标题、说明、主按钮、次按钮、轻量提示 | 大型业务表单、复杂业务判断、整页主导航 |
| `LoadingBlock` | 表达“当前区域正在加载或处理中” | 表格区、卡片区、详情区、局部表单区 | 骨架、spinner、progress、说明文案 | 业务错误展示、成功结果展示 |
| `StatusSummary` | 表达当前页面或对象的关键状态摘要 | 首页工作台、详情页顶部、报表摘要区 | 指标、状态标签、趋势、次要说明 | 复杂筛选、可编辑表单、重业务逻辑流程 |
| `ActionToolbar` | 承载当前页面或列表区域的主要操作入口 | 列表页、详情页、报表页、批量处理页 | 主按钮、次按钮、筛选入口、搜索、视图切换 | 页面标题、全局导航、复杂审批表单 |

---

## 5. 共同设计原则

## 5.1 优先解决页面模式，不抢业务语义

这类组件应该解决：

- 页面状态如何表达  
- 页面操作入口如何组织  
- 页面概览信息如何聚合  

不应该直接解决：

- “销售订单业务规则是什么”  
- “库存风险如何计算”  
- “应收账龄怎么定义”  

一旦组件开始承载明确业务名词和业务规则，应考虑升级到 `business-components` 或下沉到模块组件。

## 5.2 默认可组合，而不是一次性写死

这些组件应支持：

- 通过 `props` 切换轻量变体  
- 通过 `slots` 承载扩展区域  
- 通过 `emits` 暴露明确交互事件  

不建议：

- 通过大量布尔参数把组件做成超级开关面板  
- 把所有业务逻辑封死在内部  
- 暴露大量实例方法让父组件直接操控内部 DOM  

## 5.3 视觉上克制，中性优先

这些区块是“页面通用骨架能力”，视觉上必须克制：

- 优先使用 Aura 主题表面色和语义色  
- 强调信息层级，而不是装饰感  
- 保持留白、边界、对齐一致  
- 不使用重插图、重渐变、重阴影作为默认风格  

## 5.4 默认适配桌面端 ERP 密度

考虑到当前系统优先面向桌面端 ERP：

- 组件应默认适配高信息密度页面  
- 但不能为了紧凑而牺牲点击区、层级和可读性  
- 与 `DataTable`、`FilterBar`、`PageHeader` 组合时应保持节奏统一  

---

## 6. `EmptyStateBlock` 规范

## 6.1 组件职责

`EmptyStateBlock` 用于表达一个区域“当前没有内容”的状态，并明确下一步操作。

它适用于：

- 初始空态  
- 筛选无结果  
- 无权限空态  
- 异常失败后的占位态  
- 子模块暂无配置或未启用的说明态  

它不应用于：

- 正在加载  
- 复杂报错栈展示  
- 需要整页引导的新手流程  

## 6.2 推荐视觉结构

标准结构建议为：

1. 状态图标或轻量插图  
2. 标题  
3. 一句到两句说明文案  
4. 一个主动作  
5. 可选次动作或帮助链接  

推荐结构层级：

```text
[Icon / Illustration]
Title
Description
[Primary Action] [Secondary Action]
Optional Hint / Message
```

## 6.3 视觉原则

- 图标大于说明，但不压过页面标题  
- 默认使用中性图标和弱强调色  
- 空态区域应居中或块内对齐明确  
- 文案长度保持短小，避免变成帮助中心页面  

### 6.4 内容文案原则

空态文案必须同时回答：

- 现在为什么是空的  
- 用户下一步能做什么  

推荐：

- `当前还没有采购订单，创建第一张订单后会显示在这里。`  
- `没有找到符合当前筛选条件的记录，请尝试调整时间范围或状态。`  
- `你暂时没有访问该模块的权限，如需开通请联系管理员。`  

不推荐：

- `暂无数据`  
- `这里什么都没有`  
- `请求失败，请稍后再试` 但没有下一步指向  

## 6.5 推荐变体

建议统一支持以下 `variant`：

- `initial`：初始空态  
- `filtered`：筛选结果为空  
- `permission`：无权限  
- `error`：异常失败后的空态  
- `coming-soon`：尚未开放 / 未配置  

## 6.6 行为规范

- 主按钮只保留一个，避免空态区域本身变成操作面板  
- 次动作最多一个，避免决策负担过大  
- 与列表页结合时，优先放入 `DataTable` 的 `#empty` slot  
- 与卡片区结合时，可作为卡片主体替代内容  

## 6.7 推荐接口约定

建议接口示意：

```ts
interface EmptyStateBlockProps {
  variant?: 'initial' | 'filtered' | 'permission' | 'error' | 'coming-soon'
  title: string
  description?: string
  icon?: string
  primaryActionLabel?: string
  secondaryActionLabel?: string
  compact?: boolean
}
```

建议事件：

- `primary-action`  
- `secondary-action`  

建议插槽：

- `icon`  
- `actions`  
- `extra`  

## 6.8 PrimeVue 组合建议

推荐组合：

- `Button`  
- `Message`  
- `Tag`  
- `Card` 或普通容器  

不推荐默认组合：

- `Dialog`  
- `Toast`  
- 复杂 `Carousel` 或插画轮播  

---

## 7. `LoadingBlock` 规范

## 7.1 组件职责

`LoadingBlock` 用于表达某个页面区域正在加载、处理中或等待返回结果。

它适用于：

- 列表区首次加载  
- 卡片区内容骨架  
- 表单区提交中的局部阻塞  
- 详情页区块懒加载  
- 可计算进度的局部任务  

它不应用于：

- 成功结果  
- 失败结果  
- 无数据空态  

## 7.2 加载模式分级

建议统一支持以下 `variant`：

- `skeleton`：首选，模拟真实布局骨架  
- `spinner`：适合轻量区域等待  
- `progress`：适合可观测进度的处理任务  
- `inline`：适合局部文本级等待  
- `block`：适合短时局部阻塞  

## 7.3 视觉原则

- 默认优先使用 `Skeleton`，而不是大面积转圈  
- 骨架应尽量接近最终结构  
- 不要让 loading 占位明显大于最终内容  
- 等待说明要简短，例如 `正在加载订单明细...`  

## 7.4 不同场景建议

### 列表页

- 默认使用表格骨架行  
- 分页或筛选切换时，优先局部 loading  
- 避免整页白屏 + spinner  

### 详情页

- 摘要区与子区块允许分段加载  
- 优先保留已有内容，局部区块刷新  
- 不因单个 tab 的慢接口阻塞整页  

### 表单页

- 提交时优先按钮 loading + 局部阻塞  
- 不建议整个页面加重遮罩  

## 7.5 推荐接口约定

```ts
interface LoadingBlockProps {
  variant?: 'skeleton' | 'spinner' | 'progress' | 'inline' | 'block'
  label?: string
  progress?: number
  rows?: number
  compact?: boolean
}
```

建议插槽：

- `skeleton`  
- `default`  
- `description`  

## 7.6 PrimeVue 组合建议

推荐组合：

- `Skeleton`  
- `ProgressSpinner`  
- `ProgressBar`  
- `BlockUI`  

注意：

- `LoadingBlock` 本身是页面模式组件，不直接取代所有 PrimeVue loading 能力  
- `DataTable` 自带 `loading` 时，可由 `LoadingBlock` 统一其容器结构与文案风格  

## 7.7 反模式

不推荐：

- 页面首次加载完全空白  
- 任何场景都只用一个转圈  
- 小区域动作却整页阻塞  
- `LoadingBlock` 内塞入错误状态与空态文案  

---

## 8. `StatusSummary` 规范

## 8.1 组件职责

`StatusSummary` 用于表达页面级或对象级的关键概览信息，帮助用户在几秒内建立上下文。

它适用于：

- 工作台首页的关键指标摘要  
- 详情页顶部的对象状态概览  
- 模块首页的今日待办 / 风险 / 进度聚合  
- 报表页顶部的核心结果速览  

它不应用于：

- 明细表格  
- 可编辑表单区  
- 强依赖业务对象深度字段的专属面板  

## 8.2 信息结构

推荐包含以下信息中的 2 到 4 类：

- 当前状态  
- 关键数字  
- 趋势变化  
- 风险提示  
- 次级说明  
- 最后更新时间  

标准结构建议：

```text
Title / Object Summary
[Status Tag] [Meta Info]
Metric Cards / Status Items
Optional Hint / Secondary Description
```

## 8.3 展示模式

建议支持以下模式：

- `metrics`：指标卡模式  
- `status-list`：状态列表模式  
- `mixed`：指标 + 状态混合模式  
- `compact`：紧凑摘要模式  

## 8.4 视觉原则

- 强调数据层级，不追求视觉花哨  
- 数字突出，但不能压过页面标题体系  
- 风险状态用语义色，不靠纯颜色单独表达  
- 摘要区常与 `Tag`、轻量图标、说明文字结合  

## 8.5 内容约束

- 指标数量默认控制在 3 到 6 项  
- 页面顶部摘要不应变成“第二个数据看板”  
- 每项指标命名要稳定，避免口语化和歧义  
- 若是对象详情摘要，优先显示与当前决策最相关的信息  

## 8.6 推荐接口约定

```ts
interface StatusSummaryItem {
  key: string
  label: string
  value: string | number
  severity?: 'success' | 'info' | 'warn' | 'danger' | 'secondary'
  hint?: string
  trend?: 'up' | 'down' | 'flat'
}

interface StatusSummaryProps {
  title?: string
  mode?: 'metrics' | 'status-list' | 'mixed' | 'compact'
  items: StatusSummaryItem[]
  updatedAt?: string
  compact?: boolean
}
```

建议插槽：

- `header`  
- `item`  
- `footer`  

## 8.7 PrimeVue 组合建议

推荐组合：

- `Tag`  
- `Card`  
- `Divider`  
- `Button`（仅轻量辅助动作）  

不建议默认组合：

- 复杂图表库作为基础能力的一部分  
- 过多弹出层交互  

如果摘要需要图表，应作为模块级增强能力，而不是 `StatusSummary` 默认内置。

---

## 9. `ActionToolbar` 规范

## 9.1 组件职责

`ActionToolbar` 用于承载页面局部区域的高频操作入口，是 `FilterBar` 之外的操作聚合区。

它适用于：

- 列表页主操作区  
- 列表批量操作区  
- 详情页右上角操作区  
- 报表页导出、刷新、视图切换区  

它不应用于：

- 全局主导航  
- 页面标题区的全部职责替代  
- 大型表单内部字段编辑  

## 9.2 信息与操作布局

推荐采用三段式逻辑：

- `start`：主操作、批量操作  
- `center`：可选视图信息、状态提示  
- `end`：搜索、轻筛选、刷新、导出、更多操作  

标准结构示意：

```text
[Primary Action] [Secondary Actions]      [View Meta]      [Search] [Refresh] [Export] [More]
```

## 9.3 与 `FilterBar` 的边界

必须区分：

- `FilterBar`：负责筛选条件组织、保存视图、筛选表达  
- `ActionToolbar`：负责页面主操作和轻量操作入口  

如果一个区域主要职责是“查什么”，优先归入 `FilterBar`。  
如果一个区域主要职责是“对当前内容做什么”，优先归入 `ActionToolbar`。

## 9.4 按钮层级规则

- 主操作按钮默认只保留一个  
- 次级操作建议 2 到 4 个  
- 低频操作优先收入 `More` 菜单  
- 批量操作出现时，应有明确作用对象和数量提示  

## 9.5 交互原则

- 操作排序应符合业务优先级，而不是技术实现顺序  
- 危险操作不放在默认首位  
- 导出、刷新、视图切换等辅助操作优先靠右  
- 按钮状态需映射当前上下文，例如无选中项时禁用批量删除  

## 9.6 推荐接口约定

```ts
interface ToolbarAction {
  key: string
  label: string
  icon?: string
  severity?: 'primary' | 'secondary' | 'success' | 'warn' | 'danger' | 'contrast'
  disabled?: boolean
  loading?: boolean
}

interface ActionToolbarProps {
  title?: string
  selectedCount?: number
  compact?: boolean
  actions?: ToolbarAction[]
  moreActions?: ToolbarAction[]
  showSearch?: boolean
  searchPlaceholder?: string
}
```

建议事件：

- `action-click`  
- `search`  
- `refresh`  
- `export`  

建议插槽：

- `start`  
- `center`  
- `end`  
- `search`  
- `more-menu`  

## 9.7 PrimeVue 组合建议

推荐组合：

- `Button`  
- `SplitButton` 或 `Menu`  
- `Toolbar`  
- `IconField` + `InputText`  
- `Tag`  

注意：

- 若页面已经有完整 `FilterBar`，则 `ActionToolbar` 中的搜索只保留轻量关键字入口  
- 不把复杂多字段筛选塞回 `ActionToolbar`  

## 9.8 反模式

不推荐：

- 工具条里塞 10 个以上平铺按钮  
- 主次按钮等级混乱  
- 所有操作都做成强视觉按钮  
- 页面标题、面包屑、筛选、批量操作全部挤进一个工具条  

---

## 10. 组合块之间的协作关系

这四类组合块经常共同出现在同一个页面中，推荐的协作关系如下：

### 10.1 列表页

典型组合：

- `PageHeader`  
- `FilterBar`  
- `ActionToolbar`  
- `DataTable`  
- `EmptyStateBlock` 或 `LoadingBlock`  

### 10.2 详情页

典型组合：

- `PageHeader`  
- `StatusSummary`  
- `ActionToolbar`  
- 详情区块  
- 子区块 `LoadingBlock` / `EmptyStateBlock`  

### 10.3 工作台页

典型组合：

- 页面级 `StatusSummary`  
- 各卡片内部 `LoadingBlock`  
- 各卡片内部 `EmptyStateBlock`  
- 局部 `ActionToolbar`  

---

## 11. 与主题和视觉系统的关系

这四类基础组合块必须服从 `Aura` 主题与项目 Design Tokens 规范：

- 不直接写死品牌色和边框色  
- 使用语义色表达状态，不靠自定义魔法颜色  
- 表面色、分割线、圆角、间距统一走项目 token  
- 按钮、Tag、表格密度遵守既有组件规范  

建议风格基线：

- 专业  
- 克制  
- 清晰  
- 高密度但不压迫  
- 支持连续操作流  

---

## 12. AI 生成这些组合块时的硬边界

当 AI 为本项目生成这类页面组合块时，必须遵守：

- 不将这四类组件写成重业务耦合组件  
- 不默认把所有功能塞进一个超级 `PageToolbar`  
- 不把空态、错误态、加载态混成一个万能状态组件且无清晰变体边界  
- 不在 `StatusSummary` 中默认接入复杂图表和重图形装饰  
- 不在 `ActionToolbar` 中堆叠过多平铺按钮  
- 不绕过 PrimeVue Styled Mode 和项目 token 直接写死视觉风格  
- 不通过 Options API、mixin、隐式双向绑定等方式增加维护复杂度  

---

## 13. 推荐落地顺序

如果后续进入实现阶段，建议按如下顺序落地：

1. `EmptyStateBlock.vue`  
2. `LoadingBlock.vue`  
3. `ActionToolbar.vue`  
4. `StatusSummary.vue`  

推荐原因：

- 空态和加载态是所有页面都会先遇到的基础能力  
- 工具条会很快进入列表页和详情页开发  
- 摘要区更适合在对象详情和工作台模型稳定后统一实现  

---

## 14. 本文档在项目中的作用

本文档补齐了 `page-blocks` 层中最关键的一批基础组合块规范，作用如下：

- 让前端页面从“组件能拼起来”升级为“页面模式可复用”  
- 让空态、加载态、摘要区、操作区有统一表达方式  
- 让后续脚手架和实际 Vue 组件实现具备明确落点  
- 为 AI 自动生成页面区块、脚手架与低保真实现提供稳定边界  

建议下一步继续补：

1. **前端状态与数据流约定（views / composables / stores / services，V1.0）**  
2. **列表页标准模板约定（List Page Template，V1.0）**  
3. **详情页标准模板约定（Detail Page Template，V1.0）**
