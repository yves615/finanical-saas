# 财务SaaS系统 - DDD架构示例项目

## 项目简介

本项目是基于DDD(领域驱动设计)架构的企业级财务共享中心解决方案,用于大型集团企业的私有化部署。系统采用多租户架构(独立Schema隔离),支持费用报销、凭证生成、资金管理、自动对账等核心财务流程。

**设计文档**: [财务SaaS系统 DDD架构设计文档](./.qoder/quests/financial-system-ddd-architecture.md)

## 技术栈

### 核心框架
- **Spring Boot 3.0.12** - 应用基础框架
- **Spring Cloud Alibaba 2022.0.0.0** - 微服务治理(预留)
- **MyBatis Plus 3.5.3.1** - 持久化框架
- **Java 17** - 开发语言

### 分布式组件
- **Nacos** - 服务注册与配置中心(预留)
- **RocketMQ** - 消息队列,领域事件发布
- **Redis** - 缓存、分布式锁
- **Redisson** - 分布式锁实现
- **Sharding-JDBC** - 分库分表
- **XXL-Job** - 定时任务调度

### 数据存储
- **MySQL 8.0** - 主数据库
- **ElasticSearch** - 历史数据查询(预留)
- **Canal** - 数据同步(预留)

## 项目结构

### Maven模块划分

```
financial-saas (根目录)
├── pom.xml                                    # 父POM,统一依赖管理
├
├── financial-saas-common/                     # 公共模块
│   ├── common-core/                           # 核心工具类、异常、统一响应
│   ├── common-redis/                          # Redis封装、分布式锁
│   ├── common-mq/                             # RocketMQ封装、领域事件发布
│   └── common-web/                            # Web通用配置、拦截器
├
├── financial-saas-infrastructure/             # 基础设施层
│   ├── infra-tenant/                          # 多租户动态数据源
│   └── infra-sharding/                        # Sharding-JDBC分库分表
├
├── financial-saas-domain/                     # 领域层(DDD核心)
│   ├── domain-expense/                        # 费用报销领域
│   │   ├── entity/                            # 实体(聚合根、实体)
│   │   ├── valueobject/                       # 值对象
│   │   ├── service/                           # 领域服务
│   │   ├── repository/                        # 仓储接口
│   │   └── event/                             # 领域事件
│   ├── domain-voucher/                        # 凭证管理领域
│   ├── domain-fund/                           # 资金管理领域
│   └── domain-reconciliation/                 # 对账管理领域
├
├── financial-saas-application/                # 应用层
│   ├── application-expense/                   # 费用报销应用服务
│   ├── application-voucher/                   # 凭证管理应用服务
│   ├── application-fund/                      # 资金管理应用服务
│   └── application-reconciliation/            # 对账管理应用服务
├
├── financial-saas-interface/                  # 接口层
│   ├── interface-expense/                     # 费用报销REST API
│   ├── interface-voucher/                     # 凭证管理REST API
│   ├── interface-fund/                        # 资金管理REST API
│   └── interface-reconciliation/              # 对账管理REST API
├
├── financial-saas-job/                        # 定时任务模块
└── financial-saas-starter/                    # 启动模块
    └── src/main/
        ├── java/com/finance/saas/
        │   └── FinancialSaasApplication.java  # 启动类
        └── resources/
            └── application.yml                 # 配置文件
```

### DDD分层架构

```
┌─────────────────────────────────────────────────────────────┐
│                    接口层 (Interface)                        │
│  - Controller: REST API接口                                 │
│  - DTO: 数据传输对象                                        │
│  - Assembler: DTO与领域对象转换                             │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   应用层 (Application)                       │
│  - ApplicationService: 应用服务(流程编排)                   │
│  - EventPublisher: 领域事件发布                             │
│  - Command/Query: CQRS命令查询分离                          │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                    领域层 (Domain)                           │
│  - Entity: 实体对象、聚合根                                 │
│  - ValueObject: 值对象                                      │
│  - DomainService: 领域服务                                  │
│  - Repository Interface: 仓储接口                           │
│  - DomainEvent: 领域事件                                    │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                 基础设施层 (Infrastructure)                  │
│  - RepositoryImpl: 仓储实现                                 │
│  - Mapper: MyBatis持久化                                    │
│  - MQ: 消息队列实现                                         │
│  - Cache: 缓存实现                                          │
└─────────────────────────────────────────────────────────────┘
```

## 核心领域模型(已实现)

### 费用报销领域 (domain-expense)

#### 聚合根
- **ExpenseReport** - 费用报销单聚合根
  - 管理报销单全生命周期
  - 封装业务规则和状态转换
  - 领域行为: submit(), approve(), reject(), initiatePayment()

#### 实体
- **ExpenseItem** - 报销明细
- **ApprovalRecord** - 审批记录

#### 值对象
- **ExpenseAmount** - 报销金额(含币种)
- **ExpenseType** - 报销类型枚举(差旅费、办公费、招待费)
- **ExpenseStatus** - 报销状态枚举

#### 领域服务
- **ExpenseApprovalService** - 审批领域服务

#### 领域事件
- **ExpenseReportApprovedEvent** - 报销单审批通过事件

#### 仓储接口
- **ExpenseReportRepository** - 报销单仓储接口

## 快速开始

### 前置条件

1. **Java 17+**
2. **Maven 3.8+**
3. **MySQL 8.0+**
4. **Redis** (可选,启用分布式锁需要)
5. **RocketMQ** (可选,启用消息队列需要)

### 本地开发

#### 1. 克隆项目

```bash
cd /Users/luyiwei/Code/workspace/finanical-saas
```

#### 2. 编译项目

```bash
mvn clean install -DskipTests
```

#### 3. 数据库初始化

创建主数据库:

```sql
CREATE DATABASE finance_master CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

创建租户数据库(示例):

```sql
CREATE DATABASE finance_tenant_00 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE finance_tenant_01 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

*注: 数据库表结构SQL脚本正在开发中*

#### 4. 修改配置

编辑 `financial-saas-starter/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/finance_master
    username: your_username
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
```

#### 5. 启动应用

```bash
cd financial-saas-starter
mvn spring-boot:run
```

或者在IDE中运行 `FinancialSaasApplication.java`

#### 6. 访问API文档

启动成功后访问: http://localhost:8080/finance-saas/swagger-ui.html

## 核心业务流程

### 费用报销完整流程

```mermaid
sequenceDiagram
    participant 员工
    participant 报销服务
    participant 凭证服务
    participant 资金服务
    participant MQ

    员工->>报销服务: 1.提交报销单
    报销服务->>MQ: 发布ExpenseReportSubmittedEvent
    
    员工->>报销服务: 2.审批通过
    报销服务->>MQ: 发布ExpenseReportApprovedEvent
    
    MQ->>凭证服务: 3.消费审批通过事件
    凭证服务->>凭证服务: 自动生成凭证
    凭证服务->>MQ: 发布VoucherGeneratedEvent
    
    报销服务->>资金服务: 4.发起付款
    资金服务->>资金服务: 创建付款单
    资金服务->>MQ: 发布PaymentCompletedEvent
```

## DDD设计亮点

### 1. 聚合根封装业务逻辑

聚合根不是贫血模型,而是充血模型,封装了完整的业务逻辑:

```java
// 错误示范(贫血模型)
expenseReport.setStatus(ExpenseStatus.APPROVED);

// 正确示范(充血模型)
expenseReport.approve(approverId, approverName, comment);
```

### 2. 值对象保证不变性

```java
ExpenseAmount amount = ExpenseAmount.ofCNY(new BigDecimal("1000"));
// 金额对象创建后不可变,业务规则在构造时校验
```

### 3. 领域事件驱动

```java
// 审批通过后自动发布领域事件
expenseReport.approve(...);
// → 触发 ExpenseReportApprovedEvent
// → 凭证服务监听事件自动生成凭证
```

### 4. 仓储模式隔离持久化

领域层定义接口,基础设施层实现,领域层不依赖具体技术:

```java
public interface ExpenseReportRepository {
    ExpenseReport save(ExpenseReport expenseReport);
    Optional<ExpenseReport> findById(Long expenseReportId);
}
```

## 多租户架构

### 独立Schema隔离

- 每个租户(集团分公司)拥有独立的数据库Schema
- 数据库命名规则: `finance_tenant_{tenantId}`
- 通过动态数据源路由实现租户隔离

### 分库分表策略

- **第一层**: 按租户ID分库(独立Schema)
- **第二层**: 按业务ID Hash分表
- 示例: 凭证表分16张表,按 `voucher_id % 16` 路由

## 开发规范

### 命名规范

- 包名: `com.finance.saas.{layer}.{domain}`
- 类名: 大驼峰 (PascalCase)
- 方法名/变量名: 小驼峰 (camelCase)

### 分层依赖规则

- 接口层 → 应用层
- 应用层 → 领域层 + 基础设施层
- **领域层**: 纯业务逻辑,不依赖任何外部框架
- 基础设施层 → 领域层(实现领域层定义的接口)

## 后续开发计划

- [ ] 完善凭证管理领域模型
- [ ] 完善资金管理领域模型
- [ ] 完善对账管理领域模型
- [ ] 实现基础设施层(仓储实现、MyBatis Mapper)
- [ ] 实现应用层服务(流程编排、事务控制)
- [ ] 实现接口层(Controller、DTO、Assembler)
- [ ] 数据库表结构设计和初始化脚本
- [ ] 集成ElasticSearch历史数据查询
- [ ] 集成XXL-Job定时对账任务
- [ ] 集成Prometheus+Grafana监控

## 参考资料

- [领域驱动设计(DDD) - Eric Evans](https://www.domainlanguage.com/ddd/)
- [实现领域驱动设计 - Vaughn Vernon](https://vaughnvernon.com/)
- [Spring Cloud Alibaba官方文档](https://spring-cloud-alibaba-group.github.io/github-pages/2022/zh-cn/index.html)

## 许可证

本项目仅供学习参考使用。

## 联系方式

如有问题,请提交Issue。
