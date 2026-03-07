# PrimeVue 项目主题与 Design Tokens 规范（Aura，V1.0）

**定位：** 在 `Aura` 预设基础上，为本 ERP 系统定义可执行的 PrimeVue 主题令牌规范与项目级主题预设草案。  
**适用范围：** 所有基于 PrimeVue Styled Mode 的界面，包括全局壳层、导航、工作台、列表、详情、表单、弹窗与状态标签。  
**上位文档：** `01-ERP 系统页面布局与导航设计准则（V1.0）.md`、`04-ERP 系统视觉与样式风格规范（PrimeVue 基线，V1.0）.md`。  
**目标产出：** 为前端主题初始化、Design Tokens 治理、组件封装和 AI 生成界面提供统一的 token 基线。  
**设计基础：** 基于 PrimeVue 官方 `Styled Mode`、`Configuration`、`Aura preset`、`Button`、`DataTable`、`Dialog`、`Tag` 文档与官方仓库公开信息整理。

---

## 1. 文档目标

本文档解决以下问题：

1. 在 `Aura` 基线之上，本项目的主题应该如何落地。  
2. 哪些 token 应该放在 primitive、semantic、component 三层。  
3. 品牌主色、语义色、表面色、表单边框、表格密度该如何统一。  
4. `Button / DataTable / Dialog / Tag` 这些关键组件应遵循什么 token 约定。  
5. 如何产出一份可以直接作为项目起点的 `definePreset(Aura, ...)` 草案。  

本文档是 **实现层规范**，不是视觉概念稿。

---

## 2. 实施前提

本项目主题体系的前提如下：

- 使用 `PrimeVue Styled Mode`。  
- 使用 `Aura` 作为基础预设。  
- 使用 `definePreset` 扩展项目级主题。  
- 保持 `unstyled: false`。  
- 默认使用 `outlined` 输入风格，不全局启用 `filled`。  
- 首期默认以亮色模式为主，暗色模式作为补充方案同步定义。  
- 首期建议保持 `ripple: false`，减少中后台噪音。  

推荐初始化方式：

```ts
import PrimeVue from 'primevue/config';
import Aura from '@primeuix/themes/aura';
import { definePreset } from '@primeuix/themes';

const AderAuraPreset = definePreset(Aura, {
  // project tokens
});

app.use(PrimeVue, {
  theme: {
    preset: AderAuraPreset,
    options: {
      prefix: 'p',
      darkModeSelector: '.app-dark',
      cssLayer: false
    }
  },
  ripple: false,
  inputVariant: 'outlined'
});
```

---

## 3. Token 分层策略

PrimeVue 官方 styled mode 的核心是三层 token 结构：

- **Primitive Tokens**：原始色板、基础数值，不带业务语义。  
- **Semantic Tokens**：如 `primary`、`surface`、`focusRing`、`formField` 这类可复用的语义层。  
- **Component Tokens**：`button`、`datatable`、`dialog`、`tag` 等组件级令牌。  

本项目统一遵守以下策略：

### 3.1 Primitive 负责原材料

Primitive 只负责：
- 品牌色板
- 中性色板
- 成功 / 警告 / 危险 / 信息色板
- 圆角、阴影、间距等基础值

Primitive 不直接面向页面命名。

### 3.2 Semantic 负责系统级语义

Semantic 用于承接：
- 品牌主色与高亮
- 表面层级
- 焦点态
- 表单边框与输入状态
- 文本与对比

只要一个值可能被多个组件复用，优先放到 semantic。

### 3.3 Component 只负责组件差异化

Component token 只在以下场景使用：
- 组件确实有自己独立的视觉角色
- 无法仅靠 semantic 表达
- 多个页面都需要同一种组件级表现

例如：
- `button.primary.*`
- `datatable.body.cell.padding`
- `dialog.root.borderRadius`
- `tag.root.borderRadius`

### 3.4 项目治理顺序

统一顺序如下：

1. 先定 primitive 色板与基础值  
2. 再定 semantic 语义  
3. 再补 component token  
4. 最后才使用局部样式修正  

不允许反过来做。

---

## 4. 项目主题总策略

本项目的 `Aura` 扩展策略如下：

- 保留 `Aura` 的现代、中性、官方基线特征。  
- 替换其默认偏翠绿色主品牌色，改为更稳重的 `Indigo` 主色。  
- 保留 `Aura` 的轻量化阴影风格，但在 ERP 页面中进一步收敛为“边框优先、阴影次之”。  
- 强化 `surface`、`formField`、`datatable` 的中后台适配。  
- 用项目级 token 保证状态语义统一，不在业务组件中散写颜色。  

这意味着本项目不是“从头设计一套主题”，而是：

**用 `Aura` 做底，用项目 token 做企业 ERP 化收敛。**

---

## 5. 品牌主色规范

## 5.1 设计原则

品牌主色必须同时满足：

- 专业、稳定、可信  
- 适合高频后台操作  
- 与成功 / 警告 / 危险等业务状态有明确区分  
- 主按钮与焦点态具备足够对比度  

因此，本项目建议使用：

- **品牌主色：`indigo`**

而不直接沿用 `Aura` 默认的 `emerald` 作为主品牌色。

原因：
- `emerald` 更容易与成功态混淆。  
- `indigo` 更适合 ERP 的专业与可信气质。  
- 采用 `indigo` 后，`success` 可以保留 `emerald` 语义，不冲突。  

## 5.2 品牌主色 token 映射

建议映射：

| Token | 建议值 |
| --- | --- |
| `primary.50` | `{indigo.50}` |
| `primary.100` | `{indigo.100}` |
| `primary.200` | `{indigo.200}` |
| `primary.300` | `{indigo.300}` |
| `primary.400` | `{indigo.400}` |
| `primary.500` | `{indigo.500}` |
| `primary.600` | `{indigo.600}` |
| `primary.700` | `{indigo.700}` |
| `primary.800` | `{indigo.800}` |
| `primary.900` | `{indigo.900}` |
| `primary.950` | `{indigo.950}` |

## 5.3 品牌主色语义建议

### 亮色模式

- `primary.color`: `{primary.600}`  
- `primary.contrastColor`: `#ffffff`  
- `primary.hoverColor`: `{primary.700}`  
- `primary.activeColor`: `{primary.800}`  

### 暗色模式

- `primary.color`: `{primary.400}`  
- `primary.contrastColor`: `{surface.950}`  
- `primary.hoverColor`: `{primary.300}`  
- `primary.activeColor`: `{primary.200}`  

说明：
- 亮色模式选择 `600/700/800`，优先确保主按钮与文字对比度。  
- 暗色模式适当提亮主色，以避免在深背景上显得过闷。  

---

## 6. 语义色规范

本项目统一使用以下语义色映射：

| 语义 | 色板 | 用途 |
| --- | --- | --- |
| Primary | `indigo` | 主按钮、主链接、焦点、高亮选中 |
| Success | `emerald` | 完成、成功、已通过、已入账 |
| Warn | `amber` | 待处理、提醒、临界风险 |
| Danger | `red` | 异常、失败、驳回、不可逆操作 |
| Info | `sky` | 说明、提示、处理中、辅助反馈 |
| Secondary / Neutral | `slate` | 次级按钮、草稿、中性信息 |
| Contrast | `slate.950` / `#111827` | 少量强对比场景，不作为常规主视觉 |

### 6.1 状态与组件约定

| 状态 | 推荐组件表达 | 备注 |
| --- | --- | --- |
| 草稿 | `Tag severity="secondary"` | 中性灰，不抢主流程 |
| 待处理 | `Tag severity="warn"` | 高可见但不过分危险 |
| 处理中 | `Tag severity="info"` | 用于进行中和说明性状态 |
| 已完成 | `Tag severity="success"` | 保持稳定绿色语义 |
| 已驳回 / 异常 | `Tag severity="danger"` | 危险态统一使用红色 |

---

## 7. 表面色规范

`Aura` 的项目扩展应以 **Slate 中性色表面体系** 为主，强调结构感和稳定感。

## 7.1 表面角色划分

| 语义 | 亮色模式 | 暗色模式 | 用途 |
| --- | --- | --- | --- |
| Page Background | `{surface.50}` | `{surface.950}` | 页面主背景 |
| Card Background | `{surface.0}` | `{surface.900}` | 卡片、列表容器、详情面板 |
| Raised Surface | `{surface.0}` | `{surface.800}` | Dialog、Popover、Drawer |
| Muted Surface | `{surface.100}` | `{surface.800}` | 次级区块、工具栏、分组标题背景 |
| Border | `{surface.200}` / `{surface.300}` | `{surface.700}` | 边框、分隔线 |
| Text Primary | `{surface.800}` | `{surface.50}` | 主文字 |
| Text Secondary | `{surface.500}` | `{surface.400}` | 次级文字 |

## 7.2 使用原则

- 页面背景不使用品牌色染底。  
- 卡片和表格容器优先使用纯浅表面 + 轻边框。  
- 提升层级优先用表面差和阴影，不用彩色背景。  
- 暗色模式中仍需保留足够边界感，不能全靠纯黑。  

---

## 8. 表单边框规范

ERP 的录入场景非常密集，因此表单边框是重点规范项。

## 8.1 总体原则

- 默认全局使用 `outlined`。  
- 表单边界必须始终清晰可见。  
- 不依赖 placeholder 表示字段身份。  
- hover、focus、invalid、disabled 状态必须可快速辨识。  

## 8.2 表单边框语义建议

### 亮色模式

| Token | 建议值 | 用途 |
| --- | --- | --- |
| `formField.background` | `{surface.0}` | 默认输入背景 |
| `formField.borderColor` | `{surface.300}` | 默认边框 |
| `formField.hoverBorderColor` | `{surface.400}` | 悬停边框 |
| `formField.focusBorderColor` | `{primary.color}` | 聚焦边框 |
| `formField.invalidBorderColor` | `{red.500}` | 错误边框 |
| `formField.disabledBackground` | `{surface.100}` | 禁用背景 |
| `formField.color` | `{surface.800}` | 输入文字 |
| `formField.placeholderColor` | `{surface.500}` | 占位色 |

### 暗色模式

| Token | 建议值 | 用途 |
| --- | --- | --- |
| `formField.background` | `{surface.900}` | 默认输入背景 |
| `formField.borderColor` | `{surface.700}` | 默认边框 |
| `formField.hoverBorderColor` | `{surface.600}` | 悬停边框 |
| `formField.focusBorderColor` | `{primary.color}` | 聚焦边框 |
| `formField.invalidBorderColor` | `{red.400}` | 错误边框 |
| `formField.disabledBackground` | `{surface.800}` | 禁用背景 |
| `formField.color` | `{surface.50}` | 输入文字 |
| `formField.placeholderColor` | `{surface.400}` | 占位色 |

## 8.3 表单反馈约定

- 错误态优先显示 `border + Message` 双重反馈。  
- 焦点态既要有 `focusBorderColor`，也要有 `focusRing`。  
- 必填项不只用颜色，还要用文案或符号。  

---

## 9. DataTable 密度规范

PrimeVue DataTable 官方提供 `size` 选项，同时支持通过 component token 自定义单元格 padding。

本项目统一规定：

## 9.1 默认密度策略

- **业务列表页默认使用 `size="small"`**  
- 复杂选择弹窗、配置页、低频后台页可使用默认密度  
- `large` 仅用于展示型页面或触屏场景，ERP 主流程不使用  

## 9.2 推荐行高与 padding

| 场景 | PrimeVue size | 建议 padding | 说明 |
| --- | --- | --- | --- |
| 主业务列表 | `small` | `0.5625rem 0.75rem` | 兼顾高密度与可读性 |
| 选择型表格 | `normal` | `0.75rem 0.875rem` | 用于弹窗、选人、选物料 |
| 展示型表格 | `large` | 不建议默认启用 | 仅特殊展示页可用 |

## 9.3 DataTable 风格约定

- 表头背景保持中性，不做重品牌染色。  
- 表头 hover 和选中可以用极浅主色强调。  
- 状态列优先用 `Tag`，不对整行染色。  
- 金额列、数量列、日期列必须统一对齐规则。  
- 需要更强结构感时使用 `showGridlines`，不是默认全局开启。  
- 需要更强可扫读性时使用 `stripedRows`，但颜色差要轻。  

---

## 10. Button / Dialog / Tag Token 约定

## 10.1 Button 约定

### 角色约定

- 页面或区域只能有一个主按钮。  
- 次级动作优先用 `severity="secondary" + variant="outlined"`。  
- 危险动作优先用 `severity="danger" + variant="outlined"`，避免与主流程抢主视觉。  
- 工具栏图标按钮优先 `variant="text"`。  

### 样式约定

| 项 | 建议值 |
| --- | --- |
| 圆角 | `8px` |
| 字重 | `600` |
| 高度 | 跟随 PrimeVue 默认 + size 体系，不自造一套尺寸 |
| 阴影 | 默认不使用 raised |
| 焦点环 | 跟随主色，明显但不刺眼 |

### token 倾向

- `primary`：品牌主色驱动  
- `secondary`：表面色 + 边框驱动  
- `danger`：危险色驱动，但默认用 outlined  
- `text`：用于工具操作与页内辅助动作  

## 10.2 Dialog 约定

### 角色约定

- 用于短编辑、确认、局部补录、选择器。  
- 长表单和长流程不塞进 Dialog。  
- Footer 按钮顺序统一为：次级在左、主操作在右。  

### 样式约定

| 项 | 建议值 |
| --- | --- |
| `root.background` | `{surface.0}` / `{surface.900}` |
| `root.borderRadius` | `12px` |
| `root.shadow` | 中等层级阴影，明显高于卡片 |
| `header.padding` | `1rem 1.25rem 0.75rem 1.25rem` |
| `content.padding` | `0 1.25rem 1rem 1.25rem` |
| `footer.padding` | `0.75rem 1.25rem 1.25rem 1.25rem` |
| `title.fontWeight` | `600` |

### 视觉原则

- Dialog 通过表面抬升表达层级，不靠品牌染底。  
- 标题区和内容区节奏稳定，避免每个弹窗长得不一样。  
- Footer 保持按钮对齐规则，不根据页面随意换位。  

## 10.3 Tag 约定

### 角色约定

- Tag 是 ERP 状态表达的核心组件。  
- Tag 不承担主要操作功能。  
- Tag 以“紧凑状态块”为主，不默认使用夸张胶囊。  

### 样式约定

| 项 | 建议值 |
| --- | --- |
| 圆角 | `6px` |
| 水平 padding | `0.5rem` |
| 垂直 padding | `0.125rem` ~ `0.25rem` |
| 字重 | `600` |
| 默认形式 | 非 pill 优先 |
| icon gap | `0.25rem` |

### 状态映射

| Severity | 背景建议 | 文字建议 |
| --- | --- | --- |
| Primary | `{primary.50}` | `{primary.700}` |
| Secondary | `{surface.100}` | `{surface.700}` |
| Success | `{emerald.50}` | `{emerald.700}` |
| Info | `{sky.50}` | `{sky.700}` |
| Warn | `{amber.50}` | `{amber.800}` |
| Danger | `{red.50}` | `{red.700}` |

---

## 11. 可直接落地的 Aura 主题预设草案

下面这份草案分为两层理解：

- **第一层：`semantic` 与部分 `component` token 可以直接作为项目主题起点**  
- **第二层：`dialog` / `tag` 的 component token 命名需在你当前安装的 `@primeuix/themes` 版本中对照 preset source 二次确认**  

原因是 PrimeVue / PrimeUIX 的 component token 键在版本演进中可能发生层级调整，但整体设计方向和语义结构是稳定的。

```ts
import { definePreset } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';

export const AderAuraPreset = definePreset(Aura, {
  semantic: {
    primary: {
      50: '{indigo.50}',
      100: '{indigo.100}',
      200: '{indigo.200}',
      300: '{indigo.300}',
      400: '{indigo.400}',
      500: '{indigo.500}',
      600: '{indigo.600}',
      700: '{indigo.700}',
      800: '{indigo.800}',
      900: '{indigo.900}',
      950: '{indigo.950}'
    },
    focusRing: {
      width: '2px',
      style: 'solid',
      color: '{primary.color}',
      offset: '1px'
    },
    colorScheme: {
      light: {
        primary: {
          color: '{primary.600}',
          contrastColor: '#ffffff',
          hoverColor: '{primary.700}',
          activeColor: '{primary.800}'
        },
        highlight: {
          background: '{primary.50}',
          focusBackground: '{primary.100}',
          color: '{primary.700}',
          focusColor: '{primary.800}'
        },
        surface: {
          0: '#ffffff',
          50: '{slate.50}',
          100: '{slate.100}',
          200: '{slate.200}',
          300: '{slate.300}',
          400: '{slate.400}',
          500: '{slate.500}',
          600: '{slate.600}',
          700: '{slate.700}',
          800: '{slate.800}',
          900: '{slate.900}',
          950: '{slate.950}'
        },
        formField: {
          background: '{surface.0}',
          disabledBackground: '{surface.100}',
          borderColor: '{surface.300}',
          hoverBorderColor: '{surface.400}',
          focusBorderColor: '{primary.color}',
          invalidBorderColor: '{red.500}',
          color: '{surface.800}',
          placeholderColor: '{surface.500}'
        }
      },
      dark: {
        primary: {
          color: '{primary.400}',
          contrastColor: '{surface.950}',
          hoverColor: '{primary.300}',
          activeColor: '{primary.200}'
        },
        highlight: {
          background: 'color-mix(in srgb, {primary.400}, transparent 84%)',
          focusBackground: 'color-mix(in srgb, {primary.400}, transparent 76%)',
          color: 'rgba(255,255,255,.92)',
          focusColor: 'rgba(255,255,255,.92)'
        },
        surface: {
          0: '#ffffff',
          50: '{slate.50}',
          100: '{slate.100}',
          200: '{slate.200}',
          300: '{slate.300}',
          400: '{slate.400}',
          500: '{slate.500}',
          600: '{slate.600}',
          700: '{slate.700}',
          800: '{slate.800}',
          900: '{slate.900}',
          950: '{slate.950}'
        },
        formField: {
          background: '{surface.900}',
          disabledBackground: '{surface.800}',
          borderColor: '{surface.700}',
          hoverBorderColor: '{surface.600}',
          focusBorderColor: '{primary.color}',
          invalidBorderColor: '{red.400}',
          color: '{surface.50}',
          placeholderColor: '{surface.400}'
        }
      }
    }
  },
  components: {
    button: {
      borderRadius: '8px',
      fontWeight: '600',
      primary: {
        background: '{primary.color}',
        hoverBackground: '{primary.hover.color}',
        activeBackground: '{primary.active.color}',
        borderColor: '{primary.color}',
        hoverBorderColor: '{primary.hover.color}',
        activeBorderColor: '{primary.active.color}',
        color: '{primary.contrast.color}',
        hoverColor: '{primary.contrast.color}',
        activeColor: '{primary.contrast.color}',
        focusRing: {
          color: '{primary.color}',
          shadow: 'none'
        }
      }
    },
    datatable: {
      sortIconColor: '{surface.500}',
      header: {
        cell: {
          color: '{surface.700}',
          hover: {
            background: '{surface.50}'
          },
          selected: {
            color: '{primary.700}',
            background: '{primary.50}'
          }
        }
      },
      body: {
        cell: {
          padding: '0.5625rem 0.75rem'
        }
      }
    },
    dialog: {
      root: {
        borderRadius: '12px'
      },
      header: {
        padding: '1rem 1.25rem 0.75rem 1.25rem'
      },
      content: {
        padding: '0 1.25rem 1rem 1.25rem'
      },
      footer: {
        padding: '0.75rem 1.25rem 1.25rem 1.25rem'
      }
    },
    tag: {
      root: {
        borderRadius: '6px',
        fontWeight: '600'
      }
    }
  }
});
```

---

## 12. 项目落地约束

为了保证这份 token 规范真正可落地，后续实现时要遵守以下规则：

- 不在业务页面直接硬编码主色、状态色、边框色。  
- 不在单页里另起一套按钮视觉规则。  
- 不在组件上用大量 `!important` 对抗主题。  
- 不把 DataTable 密度控制权交给各业务随意决定。  
- 不把输入框风格混用成一半 outlined、一半 filled。  

---

## 13. 推荐的后续文档

在本文档之后，当前已补充：

1. **ERP 页面级组件视觉规范（Button、DataTable、Form、Dialog、Tag，V1.0）**  

建议继续补：

2. **PrimeVue AppShell 与布局组件实现约定（AppShell / TopNav / SideNav / PageHeader / FilterBar）**

这样就能从：

- 设计思想  
- 信息架构  
- 样式基线  
- token 规范  
- 页面组件规范  

形成一条完整链路。
