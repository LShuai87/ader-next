# ERP 后端开发规范与 DDD 分层约束（V1.0）

**版本：** V1.0  
**定位：** 约束本项目后端在包结构、DDD 分层、对象命名、事务边界、权限收口、异常处理、日志审计与测试交付方面的统一规范。  
**适用范围：** 基于 `Java 21`、`Spring Boot 3`、`MyBatis`、`PostgreSQL` 的所有后端模块。  
**上位文档：** `高密度可扩展智能 ERP 系统设计文档（V1.6 可落地优化版）.md`、`ERP 项目前后端技术选型（V1.0）.md`。  
**配套文档：** `ERP 后端测试规范与质量门禁（V1.0）.md`。  
**依赖文档：** `../04-数据与模型/ERP 数据库与实体草图（V1.0）.md`。  
**非目标：** 本文档不要求所有简单模块都做重型 DDD 落地，也不替代具体业务模块设计文档。  

---

## 1. 文档目标

本文档解决以下问题：

1. 后端多模块工程与模块内包结构如何组织。  
2. `api` / `application` / `domain` / `infrastructure` 四层分别做什么。  
3. `Request`、`Command`、`Query`、`DO`、`Entity`、`Response` 如何命名和流转。  
4. 事务、权限、异常、日志、审计、测试应该落在哪一层。  
5. 哪些做法明确禁止，避免后期演变为“控制器胖、服务乱、Mapper 万能、跨模块直连”。  

本项目后端统一采用：**多模块工程聚合 + 模块内 DDD 分层约束 + 读写适度分离（CQRS-lite）**。

---

## 2. 总体组织原则

### 2.1 先按工程模块拆分，再在模块内按业务域分层

后端工程结构优先按 `Maven` 模块拆分，再在业务模块内部保持 `api / application / domain / infrastructure` 四层边界。

推荐工程模块：

- `boot`
- `common`
- `modules/identity`
- `modules/masterdata`
- `modules/sales`
- `modules/purchase`
- `modules/inventory`
- `modules/settlement`
- `modules/workflow`
- `modules/audit`

不建议使用以下方式作为主结构：

- 在 `apps/api` 里只保留一个承载全部业务代码的单模块工程
- 全局平铺 `controller/`
- 全局平铺 `service/`
- 全局平铺 `mapper/`
- 全局平铺 `entity/`
- 全局平铺 `dto/`

因为这种结构在 ERP 项目中会让跨模块边界很快失控，后续难以识别“哪段代码属于哪个业务能力”，也不利于测试、依赖和装配边界治理。

### 2.2 推荐工程结构

```text
apps/api/
├─ pom.xml
├─ boot/
│  └─ src/main/java/com/ader/erp/boot/
│     └─ AderApiApplication.java
├─ common/
│  └─ src/main/java/com/ader/erp/common/
│     ├─ config
│     ├─ exception
│     ├─ security
│     ├─ observability
│     ├─ response
│     └─ util
└─ modules/
   ├─ sales/
   │  └─ src/main/java/com/ader/erp/sales/
   │     ├─ api
   │     │  ├─ request
   │     │  ├─ response
   │     │  └─ SalesOrderController
   │     ├─ application
   │     │  ├─ command
   │     │  ├─ query
   │     │  ├─ service
   │     │  └─ assembler
   │     ├─ domain
   │     │  ├─ model
   │     │  ├─ service
   │     │  ├─ event
   │     │  └─ repository
   │     └─ infrastructure
   │        ├─ persistence
   │        │  ├─ dataobject
   │        │  ├─ mapper
   │        │  └─ repository
   │        ├─ query
   │        │  ├─ mapper
   │        │  └─ view
   │        └─ external
   └─ inventory/
      └─ ...
```

### 2.3 `common` 模块的边界

`common` 只能放真正跨模块复用的公共能力，例如：

- 全局异常处理
- 统一返回体
- 安全上下文
- TraceId / 日志基础设施
- 通用时间、金额、分页对象

禁止把业务规则、业务状态机、业务装配逻辑塞进 `common`。  
一旦某段代码只服务于一个模块，就应该回到对应业务模块中。

---

## 3. DDD 分层职责

### 3.1 `api`：接口层

接口层负责：

- 暴露 REST API。
- 接收 `Request` 对象并做参数校验。
- 调用应用服务。
- 把应用层返回结果映射为 `Response`。
- 返回统一响应结构。

接口层禁止：

- 编写业务规则。
- 直接操作 `Mapper` / `DO`。
- 开启事务。
- 直接拼接 SQL 或查询条件。
- 直接返回领域实体或持久化对象。

接口层应保持“薄控制器”原则：**协议适配可以有，业务决策不能有**。

### 3.2 `application`：应用层

应用层负责：

- 定义具体用例，例如“创建销售订单”“审核采购单”“执行出库”。
- 编排领域对象、领域服务、仓储接口与外部网关。
- 管理事务边界。
- 管理权限校验、幂等控制、状态推进前置检查。
- 发布领域事件或集成事件。
- 对查询场景进行读模型编排。

应用层禁止：

- 直接暴露为 HTTP 接口。
- 承载底层 SQL 细节。
- 把所有业务规则都写成 if/else 流水账，而不沉淀进领域模型。
- 跨模块直接调用别的模块 `Mapper`。

原则上：

- **命令场景** 优先走领域模型与仓储接口。
- **查询场景** 可以走读模型查询，但仍属于应用层用例的一部分。

### 3.3 `domain`：领域层

领域层负责：

- 表达业务概念：聚合根、实体、值对象、领域服务、领域事件。
- 承载核心业务规则、不变量和状态流转规则。
- 定义仓储接口，而不是仓储实现。
- 表达业务语言，而不是数据库语言。

领域层禁止：

- 依赖 Controller、Mapper、外部客户端。
- 持有 `HttpServletRequest`、`Pageable`、`MultipartFile` 等接口层或框架协议对象。
- 编写具体 SQL。
- 直接依赖基础设施实现。

项目建议：

- 高复杂度单据、库存、结算、审批等模块必须有明确领域层。
- 低复杂度字典、纯配置型模块可以采用“薄领域模型”，但仍需保留分层边界。

### 3.4 `infrastructure`：基础设施层

基础设施层负责：

- 实现仓储接口。
- 持久化 `DO`。
- 调用 `MyBatis Mapper`。
- 对接 Redis、消息、文件、第三方接口。
- 提供读模型查询实现。

基础设施层禁止：

- 承载核心业务编排。
- 代替应用服务进行权限决策。
- 在 Repository / Mapper 中隐式推进业务状态。

---

## 4. 依赖方向与跨层约束

### 4.1 标准依赖方向

依赖方向应满足：

- 工程模块级：`boot -> common + modules/*`
- 工程模块级：`modules/* -> common`
- 工程模块级：业务模块之间仅允许通过受控契约依赖，禁止直接依赖对方基础设施实现
- 模块内分层：`api -> application`
- 模块内分层：`application -> domain`
- 模块内分层：`application -> domain.repository` / `query gateway interface`
- 模块内分层：`infrastructure -> domain`
- 模块内分层：`infrastructure -> application` 只允许在实现应用层声明的端口接口时出现受控依赖
- 模块内分层：`domain` 不能依赖 `api`、`application`、`infrastructure`

### 4.2 跨模块调用规则

模块之间的协作方式优先级如下：

1. 通过应用服务暴露受控用例。  
2. 通过领域事件 / 集成事件异步协作。  
3. 通过共享主数据或共享只读查询接口协作。  

明确禁止：

- `sales` 直接调用 `inventory.infrastructure.mapper.*`
- `purchase` 直接操作 `settlement` 模块表
- 为了省事在多个模块之间复制 SQL 和状态推进逻辑

### 4.3 读写适度分离（CQRS-lite）

本项目不做全量 CQRS / Event Sourcing，但推荐以下轻量规则：

- **命令模型** 关注状态一致性、业务规则和事务边界。
- **查询模型** 关注列表、详情、报表、导出和聚合展示。
- 查询场景允许绕过领域实体，直接读取 View / ReadModel。
- 但查询依然必须经过权限裁剪、数据范围控制和字段裁剪。

这与总体架构文档中“后端在查询构造层 + 应用服务层双重执行权限控制”的原则一致。

---

## 5. 对象命名与模型约定

### 5.1 命名总原则

为了减少歧义，项目内优先使用明确语义命名，而不是把所有对象都叫 `DTO` 或 `VO`。

推荐命名如下：

| 类型 | 所在层 | 作用 | 示例 |
| --- | --- | --- | --- |
| `*Request` | `api.request` | 接口入参 | `CreateSalesOrderRequest` |
| `*Response` | `api.response` | 接口出参 | `SalesOrderDetailResponse` |
| `*Command` | `application.command` | 命令用例入参 | `CreateSalesOrderCommand` |
| `*Query` | `application.query` | 查询用例入参 | `SalesOrderPageQuery` |
| `*View` | `infrastructure.query.view` / `application.query` | 读模型结果 | `SalesOrderListView` |
| `*DO` | `infrastructure.persistence.dataobject` | 持久化对象 | `SalesOrderDO` |
| 业务名词实体 | `domain.model` | 领域实体 / 聚合根 | `SalesOrder` |
| `*Repository` | `domain.repository` | 仓储接口 | `SalesOrderRepository` |
| `*RepositoryImpl` | `infrastructure.persistence.repository` | 仓储实现 | `SalesOrderRepositoryImpl` |
| `*Mapper` | `infrastructure.*.mapper` | MyBatis 映射器 | `SalesOrderMapper` |

### 5.2 `Request` 与 `Command` 不混用

推荐流转如下：

`Controller` 接收 `Request` -> 转为 `Command` / `Query` -> 应用服务处理 -> 返回 `View` / 领域结果 -> 映射成 `Response`

这样做的原因是：

- 接口协议变化不直接污染应用层。
- 应用层模型可以更贴近业务语言。
- 便于未来支持异步消费、批处理、任务调度等非 HTTP 入口。

### 5.3 `DO` 与领域实体不混用

- `DO` 以表结构与持久化便利为主。
- 领域实体以业务语义和状态约束为主。
- 查询视图对象以页面/报表展示为主。

禁止把同一个类同时当作：

- 数据库对象
- 领域对象
- 接口返回对象

---

## 6. 接口层开发约束

### 6.1 Controller 约束

每个 Controller 应满足：

- 一类资源或一组紧密相关用例对应一个 Controller。
- 只依赖应用服务，不依赖 Mapper。
- 方法上使用 `@Valid` / `@Validated`。
- 只处理协议层问题：路径参数、请求体、分页参数、响应码映射。

禁止出现：

- 在 Controller 中写库存扣减、金额计算、状态推进。
- 在 Controller 中直接查数据库。
- 在 Controller 中手动 `try-catch` 所有异常并拼接错误文案。

### 6.2 API 设计约束

- 路径使用资源化命名，例如 `/sales-orders`、`/purchase-orders/{id}`。
- 列表接口默认提供分页、排序、筛选。
- 对导出、批量操作、审批等动作使用明确动作语义接口。
- 创建、重复提交敏感操作要设计幂等机制。
- 统一返回体只保留一套命名和格式。

### 6.3 返回体约束

项目内必须统一一种返回结构，推荐固定字段：

- `code`
- `message`
- `data`
- `traceId`

一旦项目确定统一返回体命名，例如 `Result<T>` 或 `ApiResponse<T>`，不得再并存第二套格式。

---

## 7. 应用层开发约束

### 7.1 应用服务职责

应用服务应完成：

- 权限校验
- 幂等校验
- 事务控制
- 调用领域对象执行业务动作
- 调用仓储保存结果
- 发布事件
- 组装查询结果

### 7.2 事务边界

统一原则：

- 事务边界放在应用服务方法上。
- 查询方法默认 `readOnly = true`。
- Controller 不加事务。
- Domain 不加事务。
- 一个事务优先只完成一个聚合根的一次明确状态变化。

涉及跨模块协作时：

- 核心交易链路优先同步确认本地事务。
- 跨模块通知、统计、消息、AI 洞察等走异步事件。
- 不能在一个长事务中串多个外部调用。

### 7.3 权限与数据范围

应用层必须对以下能力统一收口：

- 菜单访问背后的用例权限
- 操作权限
- 数据范围权限
- 字段权限
- 导出、打印、消息通知、AI 助理等旁路能力权限

权限规则不得只停留在前端，也不得只靠 URL 放行控制。

---

## 8. 领域层开发约束

### 8.1 聚合根规则

聚合根应负责：

- 自己内部状态的合法变更。
- 对关键字段变化进行约束。
- 对外暴露业务动作方法，而不是仅暴露 setter。

例如：

- `salesOrder.submit()`
- `salesOrder.approve()`
- `salesOrder.cancel(reason)`

不建议大量出现：

- `setStatus()`
- `setAmount()`
- `setApprovedBy()`

这种“属性驱动”写法会削弱领域语义。

### 8.2 领域服务

领域服务只在以下场景使用：

- 一个规则跨多个实体或值对象。
- 一个规则明显属于领域概念，但不适合挂在某个单一实体上。

禁止把应用编排逻辑包装成“领域服务”名义下的流水账。

### 8.3 领域事件

适合发布领域事件的场景：

- 单据已提交
- 审批已通过
- 库存已冻结
- 结算已完成

领域事件用于表达**已发生的业务事实**，不用于替代同步主链路判断。

---

## 9. 基础设施层与 MyBatis 约束

### 9.1 Repository 与 Mapper 的关系

建议关系如下：

- `domain.repository.*` 定义仓储接口。
- `infrastructure.persistence.repository.*` 实现仓储接口。
- `infrastructure.persistence.mapper.*` 负责 MyBatis 数据映射。

也就是说：

- `Repository` 面向业务语义。
- `Mapper` 面向 SQL 与表结构。

不要让业务代码直接长期依赖 `Mapper`，否则仓储边界会失效。

### 9.2 SQL 组织约束

- 简单持久化 SQL 可保持简洁。
- 复杂列表、报表、导出 SQL 应集中放在查询侧 Mapper 中。
- SQL 名称应表达业务语义，不用 `selectList1`、`queryAll2` 这类命名。
- 动态 SQL 只解决查询条件拼装，不承载复杂业务规则。

### 9.3 查询侧约束

查询侧允许：

- 直接返回 `View` / `Record` / `PageResult`。
- 使用联表、聚合、窗口函数、CTE。
- 面向页面展示做只读拼装。

查询侧禁止：

- 直接推进业务状态。
- 偷偷修改审计字段。
- 混入写操作。

### 9.4 数据库迁移约束

数据库结构变更必须通过迁移脚本管理，例如 `Flyway`，禁止：

- 线上手工改表成为常态
- 结构变更不留版本记录
- 应用代码与数据库版本长期漂移

---

## 10. 横切能力约束

### 10.1 参数校验

- 请求对象优先使用 `jakarta.validation` 注解。
- 校验失败统一由全局异常处理转换为稳定错误结构。
- 同一个字段的规则优先在边界统一定义，不要散落多处重复校验。

### 10.2 异常处理

异常分层至少分为：

- 参数异常
- 业务异常
- 权限异常
- 基础设施异常
- 未知系统异常

要求：

- 使用 `@RestControllerAdvice` 统一处理。
- 错误响应可读、稳定、可定位。
- 日志保留 `traceId`，但不向前端泄露内部堆栈细节。

### 10.3 日志与审计

后端必须同时考虑“运行日志”和“业务审计”两条线：

- 运行日志用于排障与监控。
- 审计日志用于记录关键业务动作、状态变化、关键字段变化。

要求：

- 使用结构化日志。
- 至少包含 `traceId`，必要时包含 `userId`、`tenantId`、`module`、`bizId`。
- 禁止记录密码、Token、身份证号全量、银行卡号全量等敏感数据。
- 审计日志必须可追溯“谁在什么时候对什么对象做了什么动作”。

### 10.4 可观测性

建议后端统一接入：

- `health`
- `info`
- `metrics`
- 慢 SQL 监控
- 关键用例成功/失败计数
- 下游依赖超时与错误统计

---

## 11. 代码风格与实现约束

### 11.1 类与方法命名

- 类名使用完整业务语义，不使用含糊缩写。
- 方法名使用业务动作词，例如 `createOrder`、`approveOrder`、`lockInventory`。
- 避免 `doHandle`、`processData`、`commonExecute` 这类泛化命名。

### 11.2 禁止“大而全”基类滥用

谨慎使用以下模式：

- `BaseController`
- `BaseServiceImpl`
- `BaseMapper`
- `AbstractCrudService`

只有在真正能抽象出稳定、无业务歧义的公共行为时才允许使用。  
不能为了“少写代码”而把所有模块强行压到统一模板中。

### 11.3 工具类约束

可以有工具类，但必须满足：

- 无业务状态
- 无数据库访问
- 无外部依赖副作用
- 纯函数或通用格式转换

禁止把业务规则塞进 `*Util`、`*Helper`、`*Manager` 这类模糊类名中。

### 11.4 金额、数量、时间字段

统一约束：

- 金额使用 `BigDecimal`。
- 数量字段明确单位与精度。
- 时间字段统一约定时区与序列化格式。
- 状态值统一使用枚举或受控字典，不在代码里散落魔法字符串。

---

## 12. 测试与交付约束

> 详细测试分层、Mock 边界、数据库集成测试与 CI 门禁，见 `ERP 后端测试规范与质量门禁（V1.0）.md`。


### 12.1 测试分层

推荐最少测试策略：

- 领域层：单元测试
- 应用层：用例测试 / 服务测试
- 数据访问层：数据库集成测试
- API 层：接口测试或切片测试

### 12.2 关键链路测试要求

以下场景必须覆盖成功路径和失败路径：

- 单据创建
- 单据提交/审核/作废
- 库存冻结/释放/扣减
- 结算确认
- 权限拒绝
- 参数非法

### 12.3 发布前检查

每次后端交付至少确认：

1. 数据库迁移脚本齐全。  
2. 接口契约与错误结构统一。  
3. 权限和数据范围未被旁路绕过。  
4. 关键状态变化有审计记录。  
5. 日志可通过 `traceId` 串联。  
6. 关键用例有自动化测试支撑。  

---

## 13. 明确禁止事项

以下做法在本项目中明确禁止：

- Controller 直接调用 Mapper
- Controller 直接返回 `DO` / 数据库实体
- 应用服务跨模块直接访问别的模块表
- Domain 依赖 Spring MVC / MyBatis / Redis 客户端
- Mapper 内推进业务状态机
- 以 `common` 名义堆放业务代码
- 一个对象同时兼任 `Request`、`DO`、`Response`
- 导出、打印、AI 助理绕过统一权限上下文
- 手工改数据库结构但不补迁移脚本
- 大量使用 `xxxUtil` / `xxxHelper` 隐藏业务规则

---

## 14. 最终结论

本项目后端统一采用以下开发约束：

- **组织方式：** 先按多模块工程聚合，再在模块内按业务域拆分，而不是全局技术分层平铺。
- **架构方式：** `api`、`application`、`domain`、`infrastructure` 四层清晰分责。
- **建模方式：** 命令走领域模型，查询走读模型，采用适度 CQRS。
- **数据访问：** `Repository` 表达业务语义，`Mapper` 表达 SQL 细节。
- **横切能力：** 事务、权限、异常、日志、审计、测试统一收口，不允许旁路实现。

如果后续开始搭建 Spring Boot 项目骨架，应以本文档作为后端目录结构、对象命名和代码评审的直接检查标准。
