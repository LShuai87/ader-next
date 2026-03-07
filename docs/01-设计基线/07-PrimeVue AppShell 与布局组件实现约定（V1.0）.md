# PrimeVue AppShell 与布局组件实现约定（V1.0）

**定位：** 固化本 ERP 系统在前端布局层的实现约定，明确 `AppShell / TopNav / SideNav / PageHeader / FilterBar` 的职责边界、推荐组件组合、交互规则和实现模式。  
**适用范围：** 所有基于 PrimeVue + Vue 3 的桌面端后台页面，包括首页、模块工作台、列表页、详情页、报表页及后续新增业务模块。  
**上位文档：** `02-ERP 系统整体布局与信息架构方案（V1.0）.md`、`03-ERP 前端布局草图与页面模板（V1.0）.md`、`05-PrimeVue 项目主题与 Design Tokens 规范（Aura，V1.0）.md`、`06-ERP 页面级组件视觉规范（Button、DataTable、Form、Dialog、Tag，V1.0）.md`。  
**目标：** 让布局层具备统一实现方式，避免每个页面都自己拼一套壳层、头部、筛选栏和侧边导航。

---

## 1. 文档目标

本文档回答以下问题：

1. `AppShell` 在系统中的整体组成是什么。  
2. `TopNav` 应该承载什么，不应该承载什么。  
3. `SideNav` 如何服务当前业务域，而不是变成全系统巨型菜单。  
4. `PageHeader` 如何统一页面标题、面包屑、状态与操作。  
5. `FilterBar` 如何在列表页、报表页中稳定复用。  
6. 哪些 PrimeVue 组件适合直接用，哪些只能借鉴思路不能生搬硬套。  

---

## 2. 总体实现策略

基于 PrimeVue 官方文档和当前 ERP 目标，本项目统一采用以下布局策略：

- `AppShell` 作为全局壳层组件。  
- `TopNav`、`SideNav`、`PageHeader`、`FilterBar` 作为壳层下的布局级组件。  
- 这些组件优先负责结构和行为，不直接耦合具体业务。  
- 页面只负责填充内容，不重新定义壳层布局。  

### 2.1 统一布局层次

布局层次固定为：

1. `AppShell`  
2. `TopNav`  
3. `SideNav`  
4. `PageContainer`  
5. `PageHeader`  
6. `FilterBar`（按页面需要出现）  
7. `PageBody`  

### 2.2 布局层原则

- 壳层优先保证结构稳定。  
- 业务页优先在壳层约束内扩展。  
- 全局区域与页面区域不要混淆。  
- 导航、搜索、筛选、标题、操作要有固定归属。  

---

## 3. PrimeVue 组件选型原则

PrimeVue 官方说明里已经给出一些边界信号，本项目按以下方式吸收：

### 3.1 `Menubar` 适合作为简单横向导航，但不等于完整应用壳层

PrimeVue 官方文档明确指出：`Menubar` 是简单水平导航组件，更复杂的应用导航建议参考应用模板和更完整的导航模式。

因此本项目约定：

- **不直接用一个 `Menubar` 承担整个 ERP 顶部壳层。**  
- `TopNav` 可以借鉴 `Menubar` 的菜单模型与无障碍语义。  
- 真正的 ERP 顶栏应由自定义布局容器 + 若干 PrimeVue 基础组件组合完成。  

### 3.2 `PanelMenu` 适合当前业务域的树状导航

PrimeVue 官方把 `PanelMenu` 定义为 accordion + tree 的混合组件，天然适合当前模块的多层级导航。

因此本项目约定：

- `SideNav` 的主方案优先使用 `PanelMenu` 或其结构思路。  
- 仅当前业务域的二级、三级导航进入 `PanelMenu`。  
- 不把全系统一级导航都塞入 `PanelMenu`。  

### 3.3 `Drawer` 主要用于移动端或窄屏侧边导航容器

PrimeVue 官方将 `Drawer` 定义为 overlay container，而不是常驻布局列。

因此本项目约定：

- 桌面端常驻侧边栏不用 `Drawer` 实现。  
- 移动端 / 窄屏模式下，`SideNav` 切换为 `Drawer + PanelMenu`。  
- `Drawer` 只负责承载，不负责定义导航结构。  

### 3.4 `Toolbar` 适合做分区承载，不适合替代整个页面结构

PrimeVue `Toolbar` 提供 `start / center / end` 三段式插槽，适合承载页面头部工具区与筛选区。

因此本项目约定：

- `FilterBar` 可以优先以 `Toolbar` 的结构思路实现。  
- `TopNav` 的局部工具区也可借鉴 `Toolbar` 分区。  
- 但 `Toolbar` 不是 `AppShell` 本身。  

### 3.5 `Breadcrumb` 用于定位，不用于导航替代

PrimeVue 官方将 `Breadcrumb` 定义为上下文层级定位组件。

因此本项目约定：

- `PageHeader` 中可以稳定使用 `Breadcrumb`。  
- `Breadcrumb` 不承载主操作、不承载一级导航。  
- `Breadcrumb` 只反映当前页面在业务层级中的位置。  

### 3.6 `IconField` 适合搜索输入与轻量筛选输入

PrimeVue 官方 `IconField` 适用于给输入框包裹图标，本项目中非常适合：

- 全局搜索框  
- 列表页关键字查询  
- 筛选栏中的轻量搜索项  

但不应用于：
- 替代完整表单布局  
- 制造过度复杂的复合输入结构  

---

## 4. AppShell 实现约定

## 4.1 组件职责

`AppShell` 是系统最外层容器，负责：

- 全局布局骨架  
- 顶栏与侧栏的稳定布局  
- 主内容容器滚动边界  
- 响应式切换  
- 全局浮层入口挂载位  

`AppShell` 不负责：
- 某个模块页面的具体业务逻辑  
- 页面级筛选条件状态  
- 列表页和详情页的数据请求  

## 4.2 推荐结构

```text
AppShell
├─ TopNav
├─ SideNav
├─ MainRegion
│  ├─ PageHeader
│  ├─ FilterBar（可选）
│  └─ PageBody
└─ GlobalOverlays
   ├─ SearchOverlay
   ├─ NotificationPanel
   └─ CommandPanel
```

## 4.3 桌面端布局规则

- 顶部导航固定。  
- 左侧导航固定或半固定。  
- 主内容区单独滚动。  
- 页面内不再出现第二套“伪全局头部”。  

## 4.4 响应式规则

### 桌面端

- 保持左侧导航常驻。  
- 顶栏完整展示一级业务域与工具区。  

### 中小屏

- 一级业务域可部分收纳。  
- 左侧导航切换为抽屉。  
- 页面操作区优先保留主动作，其余收纳到更多菜单。  

### 移动端

- `TopNav` 保留 Logo、当前标题、搜索 / 菜单入口。  
- `SideNav` 通过 `Drawer` 打开。  
- 大量复杂列表页与报表页默认不作为首要移动端优化对象。  

## 4.5 推荐实现边界

- `AppShell` 建议作为路由级布局组件使用。  
- 路由 meta 应包含当前业务域、页面标题、面包屑等基础信息。  
- `AppShell` 通过插槽或路由视图承载具体业务页面。  

---

## 5. TopNav 实现约定

## 5.1 组件职责

`TopNav` 负责：

- 一级业务域切换  
- 全局搜索入口  
- 待办 / 通知 / 消息入口  
- 收藏 / 最近访问入口  
- 用户菜单  

`TopNav` 不负责：
- 当前业务域的全部二级菜单  
- 页面标题  
- 页面级筛选  
- 页面级批量操作  

## 5.2 推荐结构

```text
TopNav
├─ Left
│  ├─ Logo
│  ├─ WorkspaceSwitcher / DomainTabs
├─ Center
│  └─ GlobalSearchTrigger
└─ Right
   ├─ FavoritesTrigger
   ├─ NotificationsTrigger
   ├─ RecentTrigger
   └─ UserMenu
```

## 5.3 PrimeVue 推荐组合

`TopNav` 建议组合以下能力：

- 导航区：自定义布局 + `Button` / RouterLink 组合  
- 顶部搜索：`IconField + InputText`  
- 用户菜单：`Menu` + `Avatar` / `Button`  
- 计数提醒：`Badge` / `OverlayBadge`  
- 若需要轻量横向菜单模型，可借鉴 `Menubar` 的 item model 和无障碍语义  

## 5.4 实现规则

- 一级导航数量控制在 5 到 7 个。  
- 超出后通过“更多 / 应用中心”收纳，而不是横向无限滚动。  
- 顶栏高度全系统统一。  
- 顶栏不承载页面级筛选与操作栏。  
- 搜索输入默认不做超宽拉伸，优先保持顶栏信息稳定。  

## 5.5 不推荐做法

- 不直接把 `Menubar` 当完整顶栏用。  
- 不在顶栏同时叠加两排业务导航。  
- 不把页面标题放进顶栏导致页面层级混乱。  
- 不让顶栏既显示一级域又显示大量二级功能。  

---

## 6. SideNav 实现约定

## 6.1 组件职责

`SideNav` 负责：

- 展示当前业务域的二级、三级导航  
- 展示当前域的概览入口、列表入口、流程入口、报表入口  
- 让用户在当前业务域内快速切换上下文  

`SideNav` 不负责：
- 全系统总导航  
- 页面级操作  
- 页内 tab 切换  

## 6.2 推荐结构

```text
SideNav
├─ DomainSummary
│  ├─ 当前域标题
│  └─ 收藏当前模块 / 快捷入口
└─ NavTree
   ├─ 概览
   ├─ 主数据
   ├─ 单据
   ├─ 流程
   ├─ 报表
   └─ 配置
```

## 6.3 PrimeVue 推荐组合

### 桌面端

- 首选：`PanelMenu` 作为树状结构承载  
- 辅助：`Badge` 表示待办计数  
- 收藏 / 低频工具：`Button`、`Menu` 或局部 slots  

### 移动端

- 使用 `Drawer + PanelMenu` 组合  

## 6.4 导航建模建议

每个导航项建议包含：

```ts
interface DomainNavItem {
  key: string;
  label: string;
  icon?: string;
  route?: string;
  badge?: number | string;
  children?: DomainNavItem[];
  permissions?: string[];
}
```

## 6.5 实现规则

- `SideNav` 只读取当前业务域导航树。  
- 展开状态可以通过 `expandedKeys` 控制，方便恢复用户上下文。  
- 当前激活项必须清晰可见。  
- 二级和三级结构保持稳定，不允许同一业务域今天两层明天三层。  

## 6.6 不推荐做法

- 不把工作台、销售、采购、库存、财务、基础资料全部作为侧栏根节点堆进去。  
- 不把所有三级页面默认全部展开。  
- 不在侧栏里堆叠太多状态块、图表块和快捷按钮。  
- 不把页内 tab 当作侧栏层级扩展。  

---

## 7. PageHeader 实现约定

## 7.1 组件职责

`PageHeader` 是页面级标题区，负责：

- 展示当前页面标题  
- 展示面包屑  
- 展示关键状态摘要  
- 展示当前页面的主操作和次操作  

`PageHeader` 不负责：
- 全局导航  
- 页面筛选栏  
- 页面主体内容  

## 7.2 推荐结构

```text
PageHeader
├─ TopLine
│  └─ Breadcrumb
├─ MainLine
│  ├─ TitleGroup
│  │  ├─ Title
│  │  └─ Description / Meta
│  └─ ActionGroup
└─ ExtraLine（可选）
   ├─ StatusTags
   └─ SummaryItems
```

## 7.3 PrimeVue 推荐组合

- 面包屑：`Breadcrumb`  
- 状态：`Tag`  
- 动作：`Button` / `SplitButton` / `Menu`  
- 弱提示：普通文本或 `Message`（仅当必要）  

## 7.4 使用规则

- 页面标题必须稳定，不使用含糊文案。  
- 面包屑只做定位，不放主操作。  
- 主操作最多一个，放在右上区域。  
- 次级操作优先 `outlined / text / more menu`。  
- 若是详情页，可在标题附近展示状态 `Tag`。  

## 7.5 页面类型差异

### 列表页

- 标题 + 描述（可选） + 主操作按钮  
- 不需要把筛选栏塞进标题区  

### 详情页

- 标题 + 主状态 + 主操作 / 更多  
- 可展示关键摘要字段  

### 报表页

- 标题 + 时间范围说明 + 导出  
- 不在标题区堆太多统计卡  

---

## 8. FilterBar 实现约定

## 8.1 组件职责

`FilterBar` 负责页面级筛选与视图操作，通常出现在：

- 列表页  
- 报表页  
- 部分工作台明细页  

它负责：
- 关键字搜索  
- 快速筛选  
- 高级筛选入口  
- 视图切换  
- 保存视图 / 清空筛选 / 导出等弱操作  

它不负责：
- 页面标题  
- 页面主提交动作  
- 页面全局导航  

## 8.2 推荐结构

```text
FilterBar
├─ Left
│  ├─ SearchInput
│  ├─ QuickFilters
│  └─ AdvancedFilterTrigger
├─ Center（可选）
│  └─ ViewTabs / SavedViews
└─ Right
   ├─ Reset
   ├─ SaveView
   ├─ Export
   └─ More
```

## 8.3 PrimeVue 推荐组合

- 容器：`Toolbar` 或等价三段式布局容器  
- 搜索框：`IconField + InputText`  
- 快速筛选：`Select` / `MultiSelect` / `DatePicker` / `InputNumber`  
- 视图切换：`SelectButton`、`Tabs` 或自定义按钮组（需注意不是页级导航）  
- 弱操作：`Button` / `Menu` / `SplitButton`  

## 8.4 使用规则

- `FilterBar` 紧跟在 `PageHeader` 下方。  
- 搜索与筛选默认是一层，不要把所有条件都塞进第一屏。  
- 高频筛选条件常驻，低频条件进入高级筛选。  
- 保存视图和导出属于工具动作，视觉弱于页面主按钮。  
- 不把“新增”“提交”这类页面主动作放到 `FilterBar`。  

## 8.5 推荐筛选项分层

### 常驻筛选

- 关键字  
- 状态  
- 日期范围  
- 组织 / 仓库 / 部门（按业务域）  

### 高级筛选

- 低频字段  
- 高级组合条件  
- 细粒度状态子项  

## 8.6 不推荐做法

- 把 10 个以上筛选项全部常驻。  
- 筛选区和页面主标题混在同一行。  
- 用 FilterBar 承载主流程按钮。  
- 每个页面都自己发明一套筛选控件顺序。  

---

## 9. 建议的组件 API 草案

以下是项目内部推荐的布局组件 API 草案，用于前端统一封装。

## 9.1 `AppShell`

```ts
interface AppShellProps {
  domain: string;
  navItems: DomainNavItem[];
  mobileNavVisible?: boolean;
}
```

插槽建议：
- `topnav-start`
- `topnav-end`
- `sidebar-header`
- `default`
- `overlay`

## 9.2 `PageHeader`

```ts
interface PageHeaderAction {
  key: string;
  label: string;
  icon?: string;
  severity?: 'primary' | 'secondary' | 'danger' | 'contrast';
  variant?: 'outlined' | 'text';
  onClick?: () => void;
}

interface PageHeaderProps {
  title: string;
  description?: string;
  breadcrumbItems?: { label: string; route?: string }[];
  tags?: { label: string; severity?: string }[];
  actions?: PageHeaderAction[];
}
```

## 9.3 `FilterBar`

```ts
interface FilterFieldSchema {
  key: string;
  label: string;
  type: 'text' | 'select' | 'multiselect' | 'dateRange' | 'number';
  placeholder?: string;
  options?: { label: string; value: string | number }[];
  alwaysVisible?: boolean;
}

interface FilterBarProps {
  keyword?: string;
  fields?: FilterFieldSchema[];
  savedViews?: { label: string; value: string }[];
}
```

---

## 10. AI 生成布局代码时的约束

当 AI 为本系统生成布局代码时，必须遵守：

- 不直接把 `Menubar` 当作完整 `TopNav`。  
- 不把 `Drawer` 当作桌面端常驻侧栏。  
- 不把 `PageHeader` 和 `FilterBar` 混成一个组件。  
- 不把页面级按钮放进全局壳层。  
- 不让 `SideNav` 读取全系统所有模块。  
- 不在每个页面里重新写自己的标题区和筛选栏结构。  

---

## 11. 本文档在项目中的作用

本文档补齐了布局实现层，作用如下：

- 把设计基线真正转成前端可复用布局约定。  
- 让壳层、导航、标题和筛选具备稳定的归属和结构。  
- 让后续模块页面在统一布局容器中扩展，而不是各做各的。  
- 为后续落地 `AppShell.vue`、`TopNav.vue`、`SideNav.vue`、`PageHeader.vue`、`FilterBar.vue` 提供直接规范。  

当前已补充：

1. **ERP 页面交互与反馈规范（Toast、Message、ConfirmDialog、Empty State、Loading State，V1.0）**  

建议下一步继续补：

2. **前端目录与组件分层约定（layouts / shells / page-blocks / business-components）**
