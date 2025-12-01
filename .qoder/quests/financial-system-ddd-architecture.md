# 财务SaaS系统 DDD架构设计文档

## 一、系统定位

### 1.1 业务背景
本系统是为大型集团企业打造的私有化部署财务共享中心解决方案。系统服务于集团总部及各分公司,通过多租户架构实现集团内部财务流程的集中化、标准化管理。

### 1.2 核心特性
- **私有化部署**: 集团独立部署,数据完全自主可控
- **多租户隔离**: 租户即集团分公司,通过独立Schema实现数据强隔离
- **DDD架构**: 领域驱动设计,清晰的业务边界和可扩展性
- **分布式高可用**: 支持亿级数据存储,高并发记账场景
- **自动化流程**: 报销自动审批、凭证自动生成、资金自动对账

### 1.3 系统规模设定
- 集团规模: 总部+30个分公司
- 用户规模: 约5000-10000名员工
- 数据规模: 单分公司年凭证量约100-500万条
- 并发场景: 月末结账峰值QPS约1000-2000

## 二、技术栈架构

### 2.1 核心技术栈

| 技术分类 | 技术选型 | 用途说明 |
|---------|---------|---------|
| 微服务框架 | Spring Cloud Alibaba | 服务治理基础框架(预留微服务拆分能力) |
| 服务注册 | Nacos | 服务注册与配置中心 |
| 服务调用 | OpenFeign | 声明式服务调用(预留) |
| 服务网关 | Spring Cloud Gateway | 统一入口网关 |
| 负载均衡 | Ribbon | 客户端负载均衡 |
| 消息队列 | RocketMQ | 异步解耦、领域事件 |
| 分库分表 | Sharding-JDBC | 数据分片 |
| 缓存 | Redis | 热点数据缓存、分布式锁 |
| 分布式锁 | Redisson | 并发控制 |
| 任务调度 | XXL-Job | 对账任务调度 |
| 搜索引擎 | ElasticSearch | 历史数据查询 |
| 数据同步 | Canal | MySQL→ES数据同步 |
| 数据库 | MySQL 8.0 | 主数据存储 |

### 2.2 架构分层说明

```
┌─────────────────────────────────────────────────────────────┐
│                      接口层 (Interface)                      │
│  - Controller: REST API接口                                  │
│  - DTO: 数据传输对象                                         │
│  - Assembler: DTO与领域对象转换                              │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                     应用层 (Application)                      │
│  - ApplicationService: 应用服务(流程编排)                    │
│  - EventPublisher: 领域事件发布                              │
│  - Command/Query: CQRS命令查询分离                           │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      领域层 (Domain)                          │
│  - Entity: 实体对象                                          │
│  - ValueObject: 值对象                                       │
│  - DomainService: 领域服务                                   │
│  - Repository Interface: 仓储接口                            │
│  - DomainEvent: 领域事件                                     │
│  - Factory: 领域工厂                                         │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                  基础设施层 (Infrastructure)                  │
│  - RepositoryImpl: 仓储实现                                  │
│  - Mapper: MyBatis持久化                                     │
│  - MQ: 消息队列实现                                          │
│  - Cache: 缓存实现                                           │
│  - Config: 配置管理                                          │
└─────────────────────────────────────────────────────────────┘
```

## 三、DDD领域模型设计

### 3.1 限界上下文划分

系统划分为以下核心限界上下文,预留未来微服务拆分边界:

```mermaid
graph TB
    subgraph 财务共享中心系统
        A[费用报销上下文<br/>Expense Context]
        B[凭证管理上下文<br/>Voucher Context]
        C[资金管理上下文<br/>Fund Context]
        D[对账管理上下文<br/>Reconciliation Context]
        E[租户管理上下文<br/>Tenant Context]
    end
    
    A -->|报销单已支付事件| B
    A -->|发起付款命令| C
    B -->|凭证生成完成事件| D
    C -->|付款完成事件| D
    E -.->|提供租户上下文| A
    E -.->|提供租户上下文| B
    E -.->|提供租户上下文| C
```

### 3.2 核心领域模型

#### 3.2.1 费用报销上下文 (Expense Context)

**聚合根**: ExpenseReport (费用报销单)

| 领域对象 | 类型 | 职责说明 |
|---------|------|---------|
| ExpenseReport | 聚合根 | 费用报销单,管理报销全生命周期 |
| ExpenseItem | 实体 | 报销明细项 |
| ApprovalRecord | 实体 | 审批记录 |
| ExpenseAmount | 值对象 | 报销金额(含币种) |
| ExpenseType | 值对象 | 报销类型枚举 |
| ExpenseStatus | 值对象 | 报销状态枚举 |
| ApprovalChain | 值对象 | 审批链 |

**核心领域行为**:
- 提交报销: `submit()`
- 审批通过: `approve(approverId, comment)`
- 审批驳回: `reject(approverId, reason)`
- 发起付款: `initiatePayment()`

**领域事件**:
- ExpenseReportSubmittedEvent: 报销单已提交
- ExpenseReportApprovedEvent: 报销单审批通过
- ExpenseReportRejectedEvent: 报销单已驳回
- ExpensePaymentInitiatedEvent: 已发起付款

#### 3.2.2 凭证管理上下文 (Voucher Context)

**聚合根**: AccountingVoucher (会计凭证)

| 领域对象 | 类型 | 职责说明 |
|---------|------|---------|
| AccountingVoucher | 聚合根 | 会计凭证,管理借贷分录 |
| VoucherEntry | 实体 | 凭证分录(借贷方) |
| VoucherNo | 值对象 | 凭证号 |
| AccountSubject | 值对象 | 会计科目 |
| Amount | 值对象 | 金额 |
| VoucherStatus | 值对象 | 凭证状态 |
| VoucherType | 值对象 | 凭证类型 |

**核心领域行为**:
- 自动生成凭证: `generateFromExpense(expenseReport)`
- 校验借贷平衡: `validateBalance()`
- 凭证过账: `post()`
- 凭证冲销: `reverse()`

**领域事件**:
- VoucherGeneratedEvent: 凭证已生成
- VoucherPostedEvent: 凭证已过账

#### 3.2.3 资金管理上下文 (Fund Context)

**聚合根**: PaymentOrder (付款单)

| 领域对象 | 类型 | 职责说明 |
|---------|------|---------|
| PaymentOrder | 聚合根 | 付款单,管理付款流程 |
| PayeeAccount | 值对象 | 收款账户信息 |
| PaymentAmount | 值对象 | 付款金额 |
| PaymentStatus | 值对象 | 付款状态 |
| PaymentChannel | 值对象 | 付款渠道 |

**核心领域行为**:
- 创建付款单: `create(expenseReport)`
- 发起支付: `executePay()`
- 支付成功回调: `onPaySuccess()`
- 支付失败回调: `onPayFail(reason)`

**领域事件**:
- PaymentOrderCreatedEvent: 付款单已创建
- PaymentCompletedEvent: 付款已完成
- PaymentFailedEvent: 付款失败

#### 3.2.4 对账管理上下文 (Reconciliation Context)

**聚合根**: ReconciliationTask (对账任务)

| 领域对象 | 类型 | 职责说明 |
|---------|------|---------|
| ReconciliationTask | 聚合根 | 对账任务 |
| ReconciliationRecord | 实体 | 对账记录 |
| BankStatement | 实体 | 银行流水 |
| InternalPayment | 实体 | 内部付款记录 |
| ReconciliationResult | 值对象 | 对账结果 |
| DifferenceItem | 值对象 | 差异项 |

**核心领域行为**:
- 执行对账: `executeReconciliation(date)`
- 自动匹配: `autoMatch()`
- 人工处理差异: `handleDifference(item, action)`

**领域事件**:
- ReconciliationCompletedEvent: 对账完成
- DifferencesFoundEvent: 发现差异

#### 3.2.5 租户管理上下文 (Tenant Context)

**聚合根**: Tenant (租户)

| 领域对象 | 类型 | 职责说明 |
|---------|------|---------|
| Tenant | 聚合根 | 租户(分公司) |
| TenantId | 值对象 | 租户唯一标识 |
| TenantConfig | 值对象 | 租户配置信息 |
| DataSourceConfig | 值对象 | 数据源配置 |

### 3.3 核心业务流程设计

#### 流程1: 费用报销完整流程

```mermaid
sequenceDiagram
    participant User as 员工
    participant Expense as 费用报销服务
    participant Voucher as 凭证服务
    participant Fund as 资金服务
    participant Recon as 对账服务
    participant MQ as RocketMQ

    User->>Expense: 1.提交报销单
    Expense->>Expense: 创建报销单聚合根
    Expense->>MQ: 发布ExpenseReportSubmittedEvent
    
    User->>Expense: 2.审批通过
    Expense->>Expense: 审批流转
    Expense->>MQ: 发布ExpenseReportApprovedEvent
    
    MQ->>Voucher: 3.消费审批通过事件
    Voucher->>Voucher: 自动生成凭证
    Voucher->>Voucher: 校验借贷平衡
    Voucher->>MQ: 发布VoucherGeneratedEvent
    
    Expense->>Fund: 4.发起付款命令
    Fund->>Fund: 创建付款单
    Fund->>Fund: 调用银行接口付款
    Fund->>MQ: 发布PaymentCompletedEvent
    
    MQ->>Recon: 5.定时对账任务
    Recon->>Recon: 匹配银行流水与付款记录
    Recon->>Recon: 生成对账报告
```

## 四、多租户隔离方案

### 4.1 独立Schema隔离策略

采用**独立Schema方案**,每个租户(分公司)拥有独立的数据库Schema,实现数据强隔离。

#### 4.1.1 隔离架构图

```mermaid
graph TB
    subgraph 应用层
        A[财务SaaS应用]
    end
    
    subgraph 数据源路由层
        B[动态数据源路由器<br/>TenantDataSourceRouter]
    end
    
    subgraph MySQL集群
        C[(租户数据库集群<br/>finance_tenant_01)]
        D[(租户数据库集群<br/>finance_tenant_02)]
        E[(租户数据库集群<br/>finance_tenant_30)]
        F[(主数据库<br/>finance_master)]
    end
    
    A --> B
    B --> C
    B --> D
    B --> E
    A --> F
    
    F -.->|存储租户元数据| F
```

#### 4.1.2 数据源配置方案

**主数据库**: 存储租户元数据、系统配置

| 表名 | 用途 |
|-----|------|
| tenant_info | 租户基本信息(租户ID、名称、状态) |
| tenant_datasource | 租户数据源配置(JDBC URL、用户名、密码) |
| tenant_config | 租户业务配置 |

**租户数据库**: 独立Schema存储业务数据

数据库命名规则: `finance_tenant_{tenantId}`

示例:
- 集团总部: `finance_tenant_00`
- 华东分公司: `finance_tenant_01`
- 华北分公司: `finance_tenant_02`

#### 4.1.3 动态数据源切换机制

**租户上下文传递**:

通过请求链路传递租户上下文:

1. **网关层提取**: Gateway从请求Header或Token中提取TenantId
2. **上下文传递**: 通过ThreadLocal存储当前租户上下文
3. **数据源路由**: 拦截SQL执行,动态切换数据源
4. **上下文清理**: 请求结束后清理ThreadLocal

**核心组件设计**:

| 组件名称 | 职责 |
|---------|------|
| TenantContext | 租户上下文持有者(ThreadLocal) |
| TenantInterceptor | 拦截器,从请求提取租户ID |
| DynamicDataSource | 动态数据源,根据租户ID路由 |
| TenantDataSourceHolder | 数据源持有者,管理多数据源 |

### 4.2 租户数据源管理

#### 4.2.1 数据源初始化流程

```mermaid
flowchart TD
    A[应用启动] --> B[加载主数据库配置]
    B --> C[查询tenant_datasource表]
    C --> D[遍历所有租户配置]
    D --> E[创建HikariCP连接池]
    E --> F[注册到DynamicDataSource]
    F --> G{是否有新租户}
    G -->|是| D
    G -->|否| H[启动完成]
```

#### 4.2.2 新增租户流程

当集团新增分公司时:

1. 在主数据库插入租户记录
2. 创建独立Schema数据库
3. 执行DDL脚本初始化表结构
4. 注册数据源到动态数据源池
5. 刷新数据源缓存

### 4.3 跨租户场景处理

某些集团级查询需要跨租户聚合数据:

**方案**: 通过ElasticSearch构建全局视图

1. 每个租户数据通过Canal同步到ES
2. ES索引命名: `finance_{业务类型}_{tenantId}`
3. 集团级查询通过ES多索引查询实现

## 五、分库分表策略

### 5.1 分片策略设计

采用**租户ID+业务ID多规则分表**策略,兼顾租户隔离和单租户数据量扩展。

#### 5.1.1 分片维度

```mermaid
graph LR
    A[逻辑表] --> B{第一层: 租户ID}
    B --> C[Tenant_01数据库]
    B --> D[Tenant_02数据库]
    B --> E[Tenant_30数据库]
    
    C --> F{第二层: 业务ID+时间}
    F --> G[凭证表_0]
    F --> H[凭证表_1]
    F --> I[凭证表_N]
```

#### 5.1.2 核心表分片规则

**会计凭证表 (accounting_voucher)**

| 分片维度 | 分片键 | 分片算法 | 分表数量 |
|---------|-------|---------|---------|
| 第一层-数据库 | tenant_id | 独立Schema | 30个库 |
| 第二层-表 | voucher_id | Hash取模 | 每库16张表 |
| 第三层-归档 | accounting_period | 按会计期间 | 历史数据归档 |

表命名规则: `accounting_voucher_{0-15}`

分片键计算: `voucher_id % 16`

**付款流水表 (payment_record)**

| 分片维度 | 分片键 | 分片算法 | 分表数量 |
|---------|-------|---------|---------|
| 第一层-数据库 | tenant_id | 独立Schema | 30个库 |
| 第二层-表 | payment_id + create_time | Hash+时间复合 | 每库32张表 |

表命名规则: `payment_record_YYYYMM_{0-3}`

分片键计算: `(payment_id % 4) + 年月后缀`

**报销单表 (expense_report)**

不分表,单租户年报销单量可控(约5万-20万条)

### 5.2 Sharding-JDBC配置策略

#### 5.2.1 分片配置表

| 配置项 | 配置值 | 说明 |
|-------|-------|------|
| 默认数据源 | 动态路由 | 根据tenant_id路由 |
| 分片算法 | 标准分片 | 精确分片+范围分片 |
| 绑定表 | voucher-entry | 凭证主表与分录表绑定 |
| 广播表 | 会计科目表 | 每个租户库都有完整副本 |

#### 5.2.2 分片算法设计

**精确分片算法**: 用于单条查询

- 输入: 分片键值
- 输出: 目标表名
- 示例: `voucher_id=123456` → `accounting_voucher_0`

**范围分片算法**: 用于范围查询

- 输入: 分片键范围
- 输出: 目标表名集合
- 示例: `create_time BETWEEN '2024-01' AND '2024-03'` → `[payment_record_202401_*, payment_record_202402_*, payment_record_202403_*]`

### 5.3 查询优化策略

#### 5.3.1 强制路由

关键查询必须携带分片键:

| 查询场景 | 必须携带的分片键 | 是否允许全表扫描 |
|---------|----------------|----------------|
| 根据凭证ID查询 | voucher_id | 否 |
| 根据报销单查询凭证 | expense_report_id(关联查询) | 否 |
| 按时间范围查询 | create_time | 是(限制范围) |
| 导出历史数据 | 转ES查询 | - |

#### 5.3.2 分页查询优化

**禁止跨分片深度分页**:

不允许: `SELECT * FROM payment_record ORDER BY create_time LIMIT 10000, 20`

推荐方案:
- 使用游标分页: 基于上次查询的最大ID继续查询
- 转ES查询: 历史数据查询走ElasticSearch

## 六、分布式并发控制

### 6.1 并发场景识别

| 业务场景 | 并发冲突点 | 控制粒度 |
|---------|-----------|---------|
| 凭证号生成 | 凭证号唯一性 | 租户级别 |
| 余额扣减 | 账户余额一致性 | 账户级别 |
| 报销单审批 | 同一单据并发审批 | 单据级别 |
| 会计期间结账 | 防止重复结账 | 租户+会计期间 |

### 6.2 分布式锁方案

#### 6.2.1 基于Redisson的锁实现

**锁的命名规则**:

```
finance:lock:{lockType}:{tenantId}:{businessKey}
```

示例:
- 凭证号生成锁: `finance:lock:voucher_no:tenant_01:202401`
- 账户余额锁: `finance:lock:account:tenant_01:account_123`

**锁的配置参数**:

| 参数 | 配置值 | 说明 |
|-----|-------|------|
| 锁超时时间 | 30秒 | 防止死锁 |
| 等待时间 | 5秒 | 获取锁的最大等待时间 |
| 看门狗续期 | 10秒 | 自动续期间隔 |
| 锁类型 | 可重入锁 | 支持同一线程重复加锁 |

#### 6.2.2 凭证号生成并发控制流程

```mermaid
sequenceDiagram
    participant T1 as 线程1
    participant T2 as 线程2
    participant Redis as Redis
    participant DB as 数据库

    T1->>Redis: 尝试获取锁<br/>finance:lock:voucher_no:tenant_01:202401
    Redis-->>T1: 获取成功
    
    T2->>Redis: 尝试获取同一锁
    Redis-->>T2: 等待中...
    
    T1->>DB: 查询当前最大凭证号
    T1->>T1: 生成新凭证号 VOU202401001
    T1->>DB: 创建凭证记录
    T1->>Redis: 释放锁
    
    Redis-->>T2: 获取成功
    T2->>DB: 查询当前最大凭证号
    T2->>T2: 生成新凭证号 VOU202401002
    T2->>DB: 创建凭证记录
    T2->>Redis: 释放锁
```

### 6.3 重试与补偿机制

#### 6.3.1 重试策略

**适用场景**: 临时性失败(网络抖动、锁冲突)

| 重试参数 | 配置值 | 说明 |
|---------|-------|------|
| 最大重试次数 | 3次 | 超过则返回失败 |
| 重试间隔 | 200ms → 500ms → 1s | 指数退避 |
| 重试条件 | 特定异常类型 | 只重试可恢复异常 |

**不可重试场景**:
- 业务校验失败
- 数据已存在冲突
- 用户权限不足

#### 6.3.2 补偿事务机制

**凭证生成失败补偿流程**:

```mermaid
flowchart TD
    A[报销单审批通过] --> B[发布ExpenseApprovedEvent]
    B --> C[凭证服务消费事件]
    C --> D{生成凭证}
    D -->|成功| E[发布VoucherGeneratedEvent]
    D -->|失败| F[记录失败日志到补偿表]
    F --> G[XXL-Job定时扫描补偿表]
    G --> H[重新执行凭证生成]
    H --> I{是否成功}
    I -->|成功| J[标记补偿完成]
    I -->|失败| K{重试次数<5}
    K -->|是| G
    K -->|否| L[转人工处理]
```

**补偿表设计**:

| 字段 | 类型 | 说明 |
|-----|------|------|
| id | bigint | 主键 |
| tenant_id | varchar(32) | 租户ID |
| business_type | varchar(50) | 业务类型(VOUCHER_GEN) |
| business_id | varchar(64) | 业务单据ID |
| retry_count | int | 重试次数 |
| max_retry | int | 最大重试次数 |
| status | varchar(20) | 状态(PENDING/SUCCESS/FAIL) |
| error_msg | text | 错误信息 |
| next_retry_time | datetime | 下次重试时间 |

## 七、自动对账机制

### 7.1 对账业务模型

#### 7.1.1 对账维度

| 对账类型 | 对账双方 | 对账周期 | 匹配规则 |
|---------|---------|---------|---------|
| 资金对账 | 银行流水 vs 内部付款记录 | 每日 | 交易流水号+金额+时间 |
| 凭证对账 | 报销单 vs 凭证 | 每日 | 报销单ID+金额 |
| 余额对账 | 账户余额 vs 流水汇总 | 月末 | 账户ID+期末余额 |

#### 7.1.2 对账状态流转

```mermaid
stateDiagram-v2
    [*] --> 待对账
    待对账 --> 对账中: 定时任务触发
    对账中 --> 对账成功: 全部匹配
    对账中 --> 存在差异: 发现不一致
    存在差异 --> 差异处理中: 人工介入
    差异处理中 --> 对账成功: 差异解决
    差异处理中 --> 对账失败: 无法解决
    对账成功 --> [*]
    对账失败 --> [*]
```

### 7.2 对账任务调度设计

#### 7.2.1 基于XXL-Job的任务配置

| 任务名称 | 执行时间 | 路由策略 | 任务参数 |
|---------|---------|---------|---------|
| 每日资金对账 | 每天02:00 | 分片广播 | reconciliationType=FUND |
| 每日凭证对账 | 每天03:00 | 分片广播 | reconciliationType=VOUCHER |
| 月末余额对账 | 每月1日04:00 | 单机执行 | reconciliationType=BALANCE |

**分片策略**:

每个分片处理部分租户数据:
- 分片0: 处理租户1-10
- 分片1: 处理租户11-20
- 分片2: 处理租户21-30

#### 7.2.2 资金对账算法流程

```mermaid
flowchart TD
    A[定时任务触发] --> B[查询昨日银行流水]
    B --> C[查询昨日内部付款记录]
    C --> D[构建匹配Map]
    D --> E{遍历银行流水}
    E --> F[根据流水号匹配内部记录]
    F --> G{是否匹配}
    G -->|匹配成功| H[金额校验]
    H --> I{金额一致}
    I -->|是| J[标记已匹配]
    I -->|否| K[记录金额差异]
    G -->|无匹配| L[记录缺失差异]
    E --> M{是否遍历完成}
    M -->|否| E
    M -->|是| N[检查内部记录是否全部匹配]
    N --> O[生成对账报告]
    O --> P{是否有差异}
    P -->|否| Q[对账成功]
    P -->|是| R[发送差异通知]
```

### 7.3 差异处理机制

#### 7.3.1 差异类型定义

| 差异类型 | 描述 | 处理策略 |
|---------|------|---------|
| 长款 | 银行有流水,内部无记录 | 人工核实后补录 |
| 短款 | 内部有记录,银行无流水 | 检查是否到账延迟 |
| 金额差异 | 流水号匹配但金额不同 | 核实手续费扣除 |
| 时间差异 | 跨日到账 | 自动调整对账日期 |

#### 7.3.2 人工处理界面

对账差异数据展示表格:

| 差异ID | 差异类型 | 银行流水号 | 内部单号 | 银行金额 | 内部金额 | 差异金额 | 处理状态 | 操作 |
|-------|---------|-----------|---------|---------|---------|---------|---------|------|
| 001 | 金额差异 | BNK202401001 | PAY202401001 | 9998.00 | 10000.00 | -2.00 | 待处理 | 确认手续费 |
| 002 | 长款 | BNK202401002 | - | 5000.00 | - | 5000.00 | 待处理 | 补录付款单 |

## 八、历史数据查询优化

### 8.1 ES索引设计

#### 8.1.1 凭证索引结构

索引命名: `finance_voucher_{tenantId}`

| 字段名 | 类型 | 分词 | 用途 |
|-------|------|------|------|
| voucher_id | keyword | 否 | 凭证ID |
| voucher_no | keyword | 否 | 凭证号 |
| voucher_type | keyword | 否 | 凭证类型 |
| accounting_period | keyword | 否 | 会计期间 |
| total_amount | double | - | 凭证金额 |
| create_time | date | - | 创建时间 |
| creator_name | text | 是 | 制单人 |
| abstract | text | 是 | 摘要 |
| entries | nested | - | 分录明细(嵌套对象) |

#### 8.1.2 分录嵌套对象结构

```
entries: [
  {
    entry_id: "分录ID",
    direction: "借/贷",
    account_subject_code: "科目编码",
    account_subject_name: "科目名称",
    amount: 金额,
    summary: "摘要"
  }
]
```

### 8.2 Canal数据同步方案

#### 8.2.1 同步架构

```mermaid
graph LR
    A[MySQL Binlog] --> B[Canal Server]
    B --> C[RocketMQ Topic]
    C --> D[Canal消费者应用]
    D --> E[数据转换]
    E --> F[批量写入ES]
    
    D --> G[同步状态表]
```

#### 8.2.2 同步策略

| 配置项 | 配置值 | 说明 |
|-------|-------|------|
| 同步模式 | 准实时 | 延迟约1-5秒 |
| 同步表 | accounting_voucher<br/>payment_record | 核心业务表 |
| 过滤规则 | INSERT/UPDATE | 不同步DELETE |
| 批量大小 | 500条/批次 | 平衡性能与延迟 |
| 失败重试 | 3次 | 写入ES失败重试 |

#### 8.2.3 数据一致性保障

**最终一致性策略**:

1. Canal消费者记录同步位点到MySQL
2. ES写入失败时,重试3次
3. 仍失败则记录到补偿表
4. 定时任务扫描补偿表重新同步

**数据校验**:

每日凌晨执行数据一致性校验:
- 抽取MySQL近7天数据
- 与ES数据逐条对比
- 发现不一致则重新同步

### 8.3 复杂查询场景

#### 8.3.1 多维度组合查询

查询条件组合示例:

| 查询场景 | 查询条件 | ES查询类型 |
|---------|---------|-----------|
| 按期间+科目查询 | accounting_period + account_subject_code | Bool查询 |
| 按金额范围查询 | amount BETWEEN | Range查询 |
| 按摘要模糊查询 | abstract LIKE | Match查询 |
| 按制单人查询 | creator_name | Term查询 |

#### 8.3.2 聚合统计查询

统计场景示例:

| 统计需求 | ES聚合类型 | 示例 |
|---------|-----------|------|
| 按会计科目汇总金额 | Terms聚合 + Sum | 每个科目的借贷合计 |
| 按月份统计凭证数量 | Date Histogram | 每月凭证生成趋势 |
| 按凭证类型分组 | Terms聚合 | 各类型凭证占比 |

### 8.4 大数据量导出方案

#### 8.4.1 异步导出流程

```mermaid
sequenceDiagram
    participant User as 用户
    participant API as 导出接口
    participant MQ as RocketMQ
    participant Worker as 导出Worker
    participant ES as ElasticSearch
    participant MinIO as MinIO

    User->>API: 提交导出请求
    API->>API: 创建导出任务记录
    API->>MQ: 发送导出任务消息
    API-->>User: 返回任务ID
    
    MQ->>Worker: 消费导出任务
    Worker->>ES: 分页查询数据(Scroll API)
    ES-->>Worker: 返回数据批次
    Worker->>Worker: 生成Excel文件
    Worker->>MinIO: 上传文件
    Worker->>API: 更新任务状态为完成
    
    User->>API: 轮询任务状态
    API-->>User: 返回下载链接
```

#### 8.4.2 导出性能优化

| 优化点 | 方案 | 效果 |
|-------|------|------|
| 分页查询 | ES Scroll API | 避免深度分页 |
| 分批写入 | 每1000条写入一次 | 降低内存占用 |
| 压缩存储 | Excel压缩为ZIP | 减少存储空间 |
| 异步处理 | 后台Worker处理 | 不阻塞用户请求 |
| 过期清理 | 文件保留7天 | 自动清理临时文件 |

**导出限制**:

- 单次导出最大10万条
- 超过10万条需分批导出或申请权限

## 九、系统扩展性设计

### 9.1 微服务拆分预留

虽然当前为单体DDD架构,但已按限界上下文清晰划分,未来可平滑拆分为微服务:

```mermaid
graph TB
    subgraph 当前单体架构
        A[费用报销模块]
        B[凭证管理模块]
        C[资金管理模块]
        D[对账管理模块]
    end
    
    subgraph 未来微服务架构
        E[报销服务]
        F[凭证服务]
        G[资金服务]
        H[对账服务]
    end
    
    A -.拆分.-> E
    B -.拆分.-> F
    C -.拆分.-> G
    D -.拆分.-> H
```

### 9.2 弹性扩展能力

#### 9.2.1 应用层扩展

| 扩展点 | 扩展方式 | 触发条件 |
|-------|---------|---------|
| 应用实例 | 水平扩展 | CPU>70% 或 QPS>1000 |
| 数据库连接池 | 动态调整 | 连接数>80% |
| 缓存容量 | Redis集群扩容 | 内存使用>75% |

#### 9.2.2 存储层扩展

**数据库扩展路径**:

1. 主从复制: 读写分离
2. 分库扩容: 新增租户独立数据库
3. 分表扩容: 增加分表数量(如16→32张)

**ES扩展路径**:

1. 增加节点数
2. 调整分片数
3. 按时间分索引(如按年度)

## 十、非功能性设计

### 10.1 安全性设计

| 安全维度 | 实现方案 |
|---------|---------|
| 认证 | JWT Token,有效期2小时 |
| 授权 | RBAC基于角色的权限控制 |
| 数据加密 | 敏感字段AES加密存储 |
| 传输加密 | HTTPS + TLS 1.2+ |
| SQL注入防护 | MyBatis参数化查询 |
| 接口防刷 | Redis限流(令牌桶) |
| 操作审计 | 关键操作记录审计日志 |

### 10.2 可用性设计

| 可用性指标 | 目标值 | 保障措施 |
|-----------|-------|---------|
| 系统可用性 | 99.9% | 应用集群+数据库主从 |
| RTO(恢复时间) | <30分钟 | 自动故障切换 |
| RPO(数据丢失) | <5分钟 | MySQL Binlog备份 |
| 并发支持 | 2000 QPS | 应用水平扩展+缓存 |

### 10.3 异常处理策略

#### 10.3.1 异常分类

| 异常类型 | 处理策略 | 示例 |
|---------|---------|------|
| 业务异常 | 返回错误码,不重试 | 报销单审批驳回 |
| 系统异常 | 记录日志,返回通用错误 | NPE、数据库连接失败 |
| 第三方异常 | 重试3次,失败进补偿 | 银行接口调用失败 |
| 并发冲突 | 提示用户重试 | 乐观锁版本冲突 |

#### 10.3.2 统一异常响应格式

所有API返回统一JSON结构:

| 字段 | 类型 | 说明 | 示例 |
|-----|------|------|------|
| code | int | 业务状态码 | 200成功/400业务异常/500系统异常 |
| message | string | 错误描述 | "报销金额超出限额" |
| data | object | 业务数据 | 返回对象或null |
| traceId | string | 链路追踪ID | 用于日志排查 |

### 10.4 日志规范

#### 10.4.1 日志级别使用

| 日志级别 | 使用场景 |
|---------|---------|
| ERROR | 系统异常、第三方调用失败 |
| WARN | 业务异常、降级操作 |
| INFO | 关键业务流程节点 |
| DEBUG | 详细调试信息(生产关闭) |

#### 10.4.2 关键日志记录点

```mermaid
flowchart LR
    A[请求入口] -->|INFO| B[参数日志]
    B --> C[业务处理]
    C -->|INFO| D[关键节点日志]
    D --> E{处理结果}
    E -->|成功| F[INFO: 成功日志]
    E -->|失败| G[ERROR: 异常日志]
    F --> H[响应出口]
    G --> H
    H -->|INFO| I[响应日志]
```

日志必须包含:
- traceId: 全链路追踪ID
- tenantId: 租户ID
- userId: 操作用户ID
- businessId: 业务单据ID
- costTime: 耗时(毫秒)

## 十一、项目工程结构

### 11.1 Maven模块划分

```
financial-saas
├── financial-saas-parent                    # 父POM,统一依赖管理
├── financial-saas-common                     # 公共模块
│   ├── common-core                           # 核心工具类
│   ├── common-redis                          # Redis封装
│   ├── common-mq                             # RocketMQ封装
│   └── common-web                            # Web通用配置
├── financial-saas-infrastructure             # 基础设施层(跨领域)
│   ├── infra-tenant                          # 租户管理基础设施
│   ├── infra-sharding                        # 分库分表配置
│   └── infra-canal                           # Canal数据同步
├── financial-saas-domain                     # 领域层
│   ├── domain-expense                        # 费用报销领域
│   ├── domain-voucher                        # 凭证管理领域
│   ├── domain-fund                           # 资金管理领域
│   └── domain-reconciliation                 # 对账管理领域
├── financial-saas-application                # 应用层
│   ├── application-expense                   # 费用报销应用服务
│   ├── application-voucher                   # 凭证管理应用服务
│   ├── application-fund                      # 资金管理应用服务
│   └── application-reconciliation            # 对账管理应用服务
├── financial-saas-interface                  # 接口层
│   ├── interface-expense                     # 费用报销接口
│   ├── interface-voucher                     # 凭证管理接口
│   ├── interface-fund                        # 资金管理接口
│   └── interface-reconciliation              # 对账管理接口
├── financial-saas-job                        # 定时任务模块
└── financial-saas-starter                    # 启动模块
```

### 11.2 单个领域模块内部结构

以费用报销领域为例:

```
domain-expense
├── src/main/java
│   └── com.finance.domain.expense
│       ├── entity                            # 实体
│       │   ├── ExpenseReport.java            # 报销单聚合根
│       │   ├── ExpenseItem.java              # 报销明细
│       │   └── ApprovalRecord.java           # 审批记录
│       ├── valueobject                       # 值对象
│       │   ├── ExpenseAmount.java            # 报销金额
│       │   ├── ExpenseType.java              # 报销类型
│       │   ├── ExpenseStatus.java            # 报销状态
│       │   └── ApprovalChain.java            # 审批链
│       ├── service                           # 领域服务
│       │   └── ExpenseApprovalService.java   # 审批领域服务
│       ├── repository                        # 仓储接口
│       │   └── ExpenseReportRepository.java
│       ├── event                             # 领域事件
│       │   ├── ExpenseReportSubmittedEvent.java
│       │   ├── ExpenseReportApprovedEvent.java
│       │   └── ExpensePaymentInitiatedEvent.java
│       └── factory                           # 领域工厂
│           └── ExpenseReportFactory.java
```

### 11.3 DDD分层依赖关系

```mermaid
graph TD
    A[接口层 Interface] --> B[应用层 Application]
    B --> C[领域层 Domain]
    B --> D[基础设施层 Infrastructure]
    C -.定义接口.-> E[仓储接口]
    D -.实现接口.-> E
    
    style C fill:#90EE90
    style D fill:#FFB6C1
```

依赖规则:
- 接口层 → 应用层
- 应用层 → 领域层 + 基础设施层
- 领域层:纯业务逻辑,不依赖任何外部框架
- 基础设施层 → 领域层(实现领域层定义的仓储接口)

## 十二、核心流程实现概要

### 12.1 费用报销提交流程

**接口层职责**:
- 接收HTTP请求
- DTO参数校验
- DTO转换为领域对象
- 调用应用服务
- 领域对象转换为DTO返回

**应用层职责**:
- 编排业务流程
- 调用领域服务
- 发布领域事件
- 事务控制

**领域层职责**:
- 报销单业务规则校验
- 状态流转
- 生成领域事件

**基础设施层职责**:
- 数据持久化
- MQ消息发送
- 缓存操作

### 12.2 凭证自动生成流程

**触发方式**: 监听ExpenseReportApprovedEvent

**生成规则**:

费用报销类型映射到会计科目:

| 报销类型 | 借方科目 | 贷方科目 |
|---------|---------|---------|
| 差旅费 | 管理费用-差旅费 | 银行存款 |
| 办公费 | 管理费用-办公费 | 银行存款 |
| 招待费 | 管理费用-业务招待费 | 银行存款 |

**凭证号生成规则**:

格式: `VOU{会计期间}{流水号}`

示例: `VOU202401000001`

**分布式并发控制**:

使用Redis分布式锁保证凭证号唯一性,锁粒度为租户+会计期间。

### 12.3 付款流程

**付款单创建**:
- 来源: 报销单审批通过后
- 收款信息: 员工银行账户
- 付款金额: 报销金额
- 付款渠道: 企业网银接口

**付款执行**:
- 调用第三方银行接口
- 异步回调处理
- 失败重试机制(最多3次)

**状态同步**:
- 付款成功 → 发布PaymentCompletedEvent
- 报销单状态更新为"已支付"

### 12.4 对账流程

**每日自动对账**:

定时任务时间: 每日02:00

对账步骤:
1. 查询昨日银行流水(调用银行接口)
2. 查询昨日内部付款记录
3. 按流水号+金额匹配
4. 生成对账报告
5. 发现差异则发送通知

**对账结果处理**:
- 全部匹配: 标记对账成功
- 存在差异: 生成差异记录,待人工处理

## 十三、实施路径建议

### 13.1 第一阶段: 基础框架搭建(1-2周)

**目标**: 完成DDD工程结构搭建和基础设施配置

任务清单:
- [x] Maven模块划分
- [x] Spring Cloud Alibaba集成
- [x] 动态数据源配置
- [x] Sharding-JDBC配置
- [x] Redis集成
- [x] RocketMQ集成

### 13.2 第二阶段: 核心领域实现(2-3周)

**目标**: 实现费用报销完整流程

任务清单:
- [x] 费用报销领域模型
- [x] 凭证管理领域模型
- [x] 资金管理领域模型
- [x] 应用服务编排
- [x] 领域事件机制
- [x] 接口层实现

### 13.3 第三阶段: 分布式能力增强(1-2周)

**目标**: 完成并发控制和对账功能

任务清单:
- [x] Redisson分布式锁
- [x] XXL-Job对账任务
- [x] 补偿事务机制

### 13.4 第四阶段: 查询优化(1周)

**目标**: 集成ES实现历史数据查询

任务清单:
- [x] ElasticSearch集成
- [x] Canal数据同步
- [x] 复杂查询接口

### 13.5 第五阶段: 完善与优化(持续)

任务清单:
- [ ] 监控告警(Prometheus+Grafana)
- [ ] 工作流集成(Activiti)
- [ ] 报表功能(MinIO存储)
- [ ] 性能优化
- [ ] 压力测试

---

**设计文档版本**: v1.0  
**最后更新时间**: 2024-01-15
