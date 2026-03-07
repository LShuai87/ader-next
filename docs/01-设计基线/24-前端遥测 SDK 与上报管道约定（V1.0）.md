# 前端遥测 SDK 与上报管道约定（V1.0）

**定位：** 在 `22-前端监控与埋点约定（V1.0）.md` 与 `23-埋点事件字典与分析口径模板（V1.0）.md` 的基础上，进一步固化本项目在前端遥测 SDK、事件采集入口、上下文注入、事件缓冲、批量上报、失败重试、优先级分流与供应商解耦上的统一实现约定。  
**适用范围：** 所有基于 Vue 3 + PrimeVue 的 ERP 页面、壳层、路由、通用 composables、请求封装、异常处理、埋点上报能力，以及后续 AI 生成的遥测相关代码。  
**上位文档：** `09-前端目录与组件分层约定（layouts、shells、page-blocks、business-components，V1.0）.md`、`11-前端状态与数据流约定（views、composables、stores、services，V1.0）.md`、`21-页面性能与首屏加载约定（V1.0）.md`、`22-前端监控与埋点约定（V1.0）.md`、`23-埋点事件字典与分析口径模板（V1.0）.md`。  
**目标：** 让“事件从哪里采、怎样统一补齐上下文、什么时候即时发送、什么时候批量发送、失败后如何重试、如何与页面层解耦、如何避免影响主业务链路”形成可直接落地的工程规则，避免后期出现“埋点 everywhere、上报链路碎片化、供应商强耦合、事件乱丢、性能被埋点拖慢”的工程失控问题。

---

## 1. 文档目标

本文档重点回答以下问题：

1. 前端遥测 SDK 应该承担什么职责，什么不应该由它承担。  
2. 事件在前端运行时应经过哪些标准阶段，才能进入上报管道。  
3. Vue 3 项目中，遥测能力应该落在哪些层，不应该散落在哪些地方。  
4. 即时事件、批量事件、离开页事件、失败事件应该分别怎么发送。  
5. AI 在生成遥测 SDK、上报封装、路由埋点、请求拦截器和错误上报代码时，应遵守哪些硬边界。  

---

## 2. 总体设计思想

本项目的遥测能力，不是某个第三方监控 SDK 的简单接入，而是一层**前端内部的统一遥测基础设施**。

### 2.1 业务采集入口统一，供应商出口可替换

统一原则：

- 页面与业务代码只依赖项目内部遥测接口。  
- 不直接在页面中调用第三方监控平台 SDK。  
- 第三方平台、内部日志平台、数据仓库入口都放在适配层。  

这样可以保证：

- 后续更换供应商时不需要重写页面埋点。  
- 事件模型和字段规则由项目自己掌控。  
- 前端代码不会被外部平台 API 风格绑死。  

### 2.2 遥测永远是辅链路，不能反向拖慢主流程

统一原则：

- 遥测失败不能影响页面主要交互。  
- 遥测请求不能阻塞业务请求。  
- 遥测异常不能弹 Toast 影响用户。  
- 遥测逻辑不能在页面中形成大面积响应式联动。  

### 2.3 统一先标准化，再发送

任何事件在真正发出去前，至少应经过：

1. 事件名和字段校验  
2. 公共上下文补齐  
3. 事件优先级归类  
4. 去重与采样判断  
5. 管道选择与发送  

不允许页面代码直接拼出一段 JSON 后立即上报。

### 2.4 当前阶段优先做“小而稳”的 SDK

本项目当前复杂度可控，因此不建议一开始就上：

- 离线持久化重放系统  
- IndexedDB 长队列  
- 复杂规则引擎  
- 多租户动态脚本化采样中心  

当前阶段优先：

- 统一事件入口  
- 统一上下文模型  
- 统一批量与即时发送策略  
- 统一错误与路由接入  
- 统一请求耗时接入  

---

## 3. 遥测 SDK 的职责边界

### 3.1 遥测 SDK 应负责的事情

前端遥测 SDK 应负责：

- 接收标准事件输入  
- 补齐全局与页面上下文  
- 标准化事件结构  
- 执行采样与去重策略  
- 管理发送队列与发送时机  
- 统一调用传输层  
- 提供开发调试能力  

### 3.2 遥测 SDK 不应负责的事情

前端遥测 SDK 不应负责：

- 直接定义业务口径  
- 持有页面主业务状态  
- 代替后端日志系统  
- 在页面内控制业务 UI 呈现  
- 处理用户可见的异常反馈  
- 承担复杂数据清洗与分析计算  

### 3.3 与其他层的职责关系

- `views / page composables`：负责在正确时机调用遥测能力。  
- `services`：负责提供接口级耗时与失败信息。  
- `router`：负责页面进入、离开、路由错误等路由级事件。  
- `AppShell`：负责注入应用级上下文。  
- `Telemetry SDK`：负责标准化、缓冲、分流、发送。  

---

## 4. 总体架构与事件流转

本项目推荐采用如下标准流转：

```text
View / Shell / Router / Composable / Service
  -> Telemetry API
  -> Event Normalize
  -> Context Enrich
  -> Validate
  -> Sampling / Dedup / Priority Classify
  -> Queue
  -> Flush Strategy Select
  -> Transport
  -> Telemetry Gateway
  -> Monitoring / Analytics Backend
```

### 4.1 推荐的分层架构图

```text
src/app/plugins/telemetry.ts
  └─ 创建 TelemetryClient
      ├─ ContextManager
      │  ├─ AppContext
      │  ├─ UserContext
      │  ├─ RouteContext
      │  └─ SessionContext
      ├─ EventNormalizer
      ├─ EventValidator
      ├─ SamplingPolicy
      ├─ DedupPolicy
      ├─ QueueManager
      ├─ FlushScheduler
      ├─ Reporter
      └─ TransportAdapter
```

### 4.2 推荐的数据出口路径

优先建议：

```text
Frontend Telemetry SDK
  -> Internal Telemetry Gateway / BFF
  -> Monitoring Vendor / Data Platform / Warehouse
```

不优先建议：

```text
Frontend Page Code
  -> Third-party SDK A
Frontend Page Code
  -> Third-party SDK B
Frontend Page Code
  -> Internal Analytics API
```

原因是直接多出口会导致：

- 事件定义难统一  
- 字段难统一  
- 页面层耦合过深  
- 后续替换成本极高  

---

## 5. 标准事件包模型

本项目推荐前端内部统一使用“标准事件包”，再由传输层转成具体上报格式。

### 5.1 标准事件包建议结构

```ts
interface TelemetryEventEnvelope {
  meta: {
    eventName: string
    eventTime: string
    sdkVersion: string
    schemaVersion: string
    env: 'dev' | 'test' | 'staging' | 'prod'
    release: string
    priority: 'critical' | 'important' | 'normal'
    channel: 'immediate' | 'batch' | 'beacon'
  }
  context: {
    moduleKey?: string
    pageKey?: string
    routePath?: string
    userId?: string
    roleCodes?: string[]
    tenantId?: string
    orgId?: string
    entryKey?: string
  }
  trace: {
    appSessionId?: string
    pageVisitId?: string
    actionId?: string
    requestId?: string
    traceId?: string
  }
  outcome: {
    result?: 'success' | 'fail' | 'cancel' | 'timeout'
    durationMs?: number
    errorType?: string
    errorCode?: string
    httpStatus?: number
  }
  payload: {
    objectKey?: string
    actionKey?: string
    blockKey?: string
    targetId?: string
    extra?: Record<string, unknown>
  }
}
```

### 5.2 结构设计原则

统一原则：

- `meta` 放协议与发送策略信息。  
- `context` 放页面与用户上下文。  
- `trace` 放链路关联字段。  
- `outcome` 放结果与耗时。  
- `payload` 放事件特有字段。  

### 5.3 关于 `payload.extra`

`payload.extra` 只作为有限扩展位，不应演变成“什么都往里塞”的黑盒字段。

统一规则：

- 优先显式字段，不优先无结构大对象。  
- `extra` 中字段必须可解释、可治理。  
- 不允许放入表单全文、富文本原文、完整响应体。  

---

## 6. 事件优先级与发送策略

### 6.1 三档优先级

建议统一分为三档：

- `critical`：关键失败与致命异常  
- `important`：核心页面体验、关键业务动作结果  
- `normal`：一般交互与辅助行为事件  

### 6.2 `critical` 事件

典型事件：

- `app.router.chunk-load.fail`  
- Vue 运行时异常  
- 页面初始化致命失败  
- 关键业务动作失败，如提交失败、保存失败  

发送策略：

- 优先即时发送  
- 失败时短重试  
- 页面离开时优先尝试 `sendBeacon` 或 `keepalive`  
- 默认不采样  

### 6.3 `important` 事件

典型事件：

- `page.xxx.enter`  
- `page.xxx.first-screen-ready`  
- `biz.xxx.submit.success`  
- `biz.xxx.export.success`  
- `api.xxx.fail`  

发送策略：

- 小批量发送  
- 刷新间隔较短  
- 成功事件按需采样，失败事件不采样  

### 6.4 `normal` 事件

典型事件：

- 一般点击  
- tab 切换  
- 工作台快捷入口点击  
- 常规列表筛选提交  

发送策略：

- 批量发送  
- 可采样  
- 页面隐藏或定时批量冲刷  

### 6.5 默认发送通道建议

| 优先级 | 默认通道 | 默认采样 | 说明 |
| --- | --- | --- | --- |
| `critical` | `immediate` | `100%` | 不允许因采样丢失核心失败 |
| `important` | `batch` | `100% fail / success按需` | 兼顾完整性与开销 |
| `normal` | `batch` | `按需` | 控制体量 |
| `leave` 类事件 | `beacon` | `按需` | 页面卸载前优先送出 |

---

## 7. 上报管道标准阶段

### 7.1 `collect`：采集

采集阶段只做一件事：接收标准事件输入。

允许来源：

- `router`  
- `AppShell`  
- 页面级 composables  
- 业务级 composables  
- 请求拦截器  
- 全局错误处理器  

### 7.2 `normalize`：标准化

标准化阶段负责：

- 自动补齐 `eventTime`、`release`、`env`  
- 统一事件结构形态  
- 映射别名字段到标准字段  

### 7.3 `enrich`：上下文补齐

上下文补齐阶段负责注入：

- 当前用户与角色  
- 当前模块与页面  
- 当前页面访问 ID  
- 当前动作链路 ID  
- 当前请求链路 ID  

### 7.4 `validate`：校验

校验阶段负责：

- 校验事件名是否存在于字典  
- 校验关键字段是否缺失  
- 校验敏感字段是否误入  
- 校验枚举值是否合法  

### 7.5 `policy`：策略处理

策略阶段负责：

- 判断优先级  
- 判断发送通道  
- 执行采样  
- 执行短时去重  

### 7.6 `queue`：入队

非即时事件进入缓冲队列，等待批量冲刷。

### 7.7 `flush`：冲刷

根据策略选择：

- 即时发送  
- 定时批量发送  
- 页面隐藏时发送  
- 页面卸载前 `beacon` 发送  

### 7.8 `transport`：传输

传输层只做网络发送与结果回报，不负责业务逻辑。

---

## 8. 队列、批量与重试约定

### 8.1 当前阶段推荐实现

对于当前 0 到 1 项目，建议采用：

- 内存队列  
- 短周期批量发送  
- 页面隐藏时强制冲刷  
- 失败后有限次重试  

不推荐当前阶段默认启用：

- 长期离线缓存  
- IndexedDB 持久队列  
- 超复杂重试恢复系统  

### 8.2 推荐默认阈值

建议默认值：

- `batchSize = 10`  
- `flushIntervalMs = 5000`  
- `maxQueueSize = 200`  
- `retryTimes = 2`  
- `retryBackoffMs = 1000 -> 3000`  

这些值不是最终死值，但应作为项目初始默认值。

### 8.3 队列满时的处理

当队列达到上限时，统一原则：

- 优先保留 `critical` 与 `important` 事件  
- 优先丢弃低优先级、可采样事件  
- 必要时记录 SDK 内部丢弃计数  

### 8.4 重试规则

统一建议：

- 仅对可重试网络失败做有限次重试  
- 不对校验失败事件重试  
- 不对被本地策略拒绝的事件重试  
- 重试失败后静默丢弃并记录内部统计  

### 8.5 页面离开时的发送策略

页面离开、刷新、关闭前：

- 优先用 `navigator.sendBeacon`  
- 不支持时退回 `fetch keepalive`  
- 仍不应阻塞页面关闭  

---

## 9. Vue 3 项目中的落点约定

基于 `vue-best-practices`，本项目遥测能力应遵守 Vue 分层边界。

### 9.1 推荐目录结构

建议按如下方式组织：

```text
src/
  app/
    plugins/
      telemetry.ts
    providers/
      telemetry/
        TelemetryProvider.ts
        telemetryContext.ts
  composables/
    telemetry/
      useTelemetry.ts
      usePageTelemetry.ts
      useActionTelemetry.ts
  services/
    telemetry/
      telemetryClient.ts
      telemetryReporter.ts
      telemetryTransport.ts
      telemetryPolicies.ts
      requestTelemetryInterceptor.ts
  types/
    telemetry.ts
  utils/
    telemetry/
      normalize.ts
      validate.ts
      sampling.ts
      dedupe.ts
      beacon.ts
```

### 9.2 各层职责说明

- `app/plugins/telemetry.ts`：创建并安装全局遥测实例。  
- `app/providers/telemetry/`：维护应用级上下文与注入能力。  
- `composables/telemetry/`：提供页面与动作层使用接口。  
- `services/telemetry/`：实现 SDK 核心能力、队列与传输。  
- `types/telemetry.ts`：定义事件包与配置类型。  
- `utils/telemetry/`：放置纯函数策略工具。  

### 9.3 为什么不推荐把遥测队列放进 `store`

遥测队列不应默认进入 `Pinia` 或全局响应式 store，因为：

- 队列不是用户可见状态  
- 队列变化不应触发 UI 渲染  
- 响应式深监听会增加重复埋点和性能风险  

更推荐：

- 使用 SDK 内部类、模块单例或非响应式服务对象管理队列  
- 只有调试状态才按需暴露只读快照  

### 9.4 为什么不推荐依赖 `watch / watchEffect` 触发核心事件

核心原因：

- 容易重复发送  
- 依赖变化难以控频  
- 页面恢复时机不稳定  
- 首屏事件和动作结果事件会被误触发  

统一原则：

- 页面进入、首屏完成、动作完成、请求完成，都应由明确生命周期节点触发。  
- 不用不稳定响应式联动代替业务时机。  

---

## 10. 推荐的对外 API 设计

### 10.1 页面与业务代码只接触稳定 API

推荐对外暴露以下能力：

- `track(eventName, payload)`  
- `trackPageEnter(context)`  
- `trackPageLeave(context)`  
- `trackFirstScreenReady(context)`  
- `trackActionStart(context)`  
- `trackActionSuccess(context)`  
- `trackActionFail(context)`  
- `trackError(context)`  

### 10.2 不推荐的 API 设计方式

不推荐：

- 页面里直接 `fetch('/telemetry')`  
- 业务组件直接依赖第三方监控实例  
- 到处出现不同签名的 `reportEvent()`、`sendTrack()`、`pushLog()`  

### 10.3 推荐的 composable 拆分

建议至少拆分为：

- `useTelemetry()`：最基础统一入口  
- `usePageTelemetry()`：封装页面进入、离开、首屏、区块事件  
- `useActionTelemetry()`：封装保存、提交、导出等动作链路  

### 10.4 动作链路约定

对于保存、提交、导出等动作，建议形成如下链路：

```text
action start
  -> optional pending state
  -> success / fail
```

如果当前阶段不打算记录 `start`，至少要保证：

- `success` 与 `fail` 使用同一 `actionId`  
- 分析成功率时按 `actionId` 去重  

---

## 11. 路由、错误与请求拦截接入约定

### 11.1 路由接入

推荐在 `router` 层统一接入：

- 页面进入  
- 页面离开  
- 路由切换失败  
- 动态分包加载失败  

### 11.2 全局错误接入

建议统一接入：

- `app.config.errorHandler`  
- `window.onerror`  
- `window.onunhandledrejection`  

这些事件应统一映射到标准错误事件，不允许三套错误格式并存。

### 11.3 请求层接入

推荐在统一请求封装或拦截器中接入：

- 请求开始时间记录  
- 请求完成耗时计算  
- 请求失败映射 `errorType / errorCode`  
- `requestId / traceId` 透传  

### 11.4 请求层只产出接口级事件

请求层不应：

- 决定页面级首屏是否完成  
- 决定用户是否看到错误提示  
- 决定业务动作最终是否成功  

这些判断应由更上层 composable 做语义归并。

---

## 12. 配置、环境与开关约定

### 12.1 推荐配置项

建议统一配置：

- `enabled`：是否开启遥测  
- `appId`：应用标识  
- `sdkVersion`：SDK 版本  
- `schemaVersion`：事件协议版本  
- `endpoint`：上报入口  
- `batchSize`：批量数量  
- `flushIntervalMs`：冲刷间隔  
- `maxQueueSize`：最大队列长度  
- `sampleRules`：采样规则  
- `debug`：开发环境调试开关  

### 12.2 环境策略建议

- `dev`：允许本地打印日志与调试面板  
- `test / staging`：可完整验证上报与字段结构  
- `prod`：关闭冗余调试输出，只保留必要诊断能力  

### 12.3 调试能力建议

建议在开发环境提供：

- 控制台打印最近事件  
- 当前上下文快照  
- 当前队列长度  
- 最近发送结果  

但这些能力不应泄露到生产用户界面。

---

## 13. 与供应商和平台的解耦约定

### 13.1 统一适配器接口

建议统一适配层接口，例如：

- `sendBatch(events)`  
- `sendImmediate(event)`  
- `sendBeacon(events)`  

### 13.2 不让业务代码感知外部平台差异

页面和业务代码不应知道：

- 当前接的是哪家监控平台  
- 上报 URL 的具体细节  
- 外部平台要求的字段名映射  

### 13.3 优先保留内部协议版本

即使第三方平台变更字段要求，也优先在适配层转换，不反向改写业务侧事件定义。

---

## 14. 当前项目推荐的 MVP 实施顺序

对于当前从 0 到 1 的 ERP 项目，建议按以下顺序实施。

### 14.1 第一阶段

先落最小可用链路：

1. `TelemetryClient` 统一入口  
2. 应用级上下文注入  
3. 路由进入 / 离开 / 分包失败接入  
4. 全局错误接入  
5. 请求耗时与失败接入  
6. 内存队列 + 批量发送  

### 14.2 第二阶段

再补页面与业务语义能力：

1. `usePageTelemetry()`  
2. `useActionTelemetry()`  
3. 首屏就绪事件  
4. 保存 / 提交 / 导出动作链路  
5. 区块级失败与恢复事件  

### 14.3 第三阶段

稳定后再考虑：

1. 更细的采样规则  
2. 更丰富的调试能力  
3. 供应商多出口适配  
4. 可选的短时持久化缓存  

---

## 15. AI 生成遥测相关代码时的硬边界

后续 AI 在生成遥测 SDK、埋点封装与接入代码时，必须遵守以下规则：

1. 不允许页面直接依赖第三方监控平台 SDK。  
2. 不允许页面代码直接拼装网络请求把事件发往监控地址。  
3. 不允许把遥测队列放进全局响应式 store 作为默认实现。  
4. 不允许用 `watch / watchEffect` 作为核心事件的主要触发机制。  
5. 不允许遥测失败打断页面主流程、弹出用户可见错误反馈。  
6. 不允许把未经过字典定义的事件直接写入实现。  
7. 不允许在没有 `pageVisitId / actionId / requestId` 约定的情况下随意计算链路指标。  
8. 不允许在 SDK 层直接处理业务页面文案、表单原文或敏感信息。  
9. 不允许把供应商字段模型直接暴露给页面层。  
10. 必须优先使用统一 `TelemetryClient + composables + transport adapter` 的分层结构。  

---

## 16. 一句话结论

本项目的前端遥测实现，不是“哪里要埋点就往哪里塞代码”，而是要建立一条**统一采集、统一补齐、统一缓冲、统一发送、统一解耦**的前端遥测基础链路，让后续 AI 和人工实现都能在稳定边界内持续扩展。