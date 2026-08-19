# VERP

A Spring Boot 3 / Java 21 ERP backend. Packages are split by **why the code changes**, not by technical feature names.

- [English](#english)
- [中文](#中文)

---

## English

### Top-level layers

```
com.lsxuan.verp/
├── domain/            business rules
├── application/       use-case orchestration
├── infrastructure/    technical implementations
└── interfaces/        external entry points
```

| Layer | Changes when… |
|---|---|
| `domain` | a business rule changes |
| `application` | the order of a use case changes |
| `infrastructure` | a technical choice changes (DB, framework, mapper) |
| `interfaces` | an external protocol changes (REST, gRPC, mock) |

Dependency direction is always:

```
interfaces → application → domain ← infrastructure
```

`domain` sits in the center and depends on nothing else.

### `domain/product` — the business model

```
domain/product/
├── model/          Category (and later Spu, Sku, …)
└── repository/     CategoryRepository (interface only)
```

**`model/`** holds the rich domain object. `Category` owns the “max 2 levels” rule through a private constructor and factory methods (`createTopLevel` / `createSubCategory`). This package does not know MyBatis-Plus or Spring; it is plain Java.

**`repository/`** holds ports only. `CategoryRepository` says “I need save/find”. It does not say MySQL. Infrastructure supplies the implementation (dependency inversion).

### `application/product` — the orchestrator

```
application/product/
└── CategoryService
```

`CategoryService` decides **who to call, in what order, and where the transaction starts** (`@Transactional` lives here). It does **not** decide whether a child category is allowed — that stays inside `Category`.

Rule of thumb:

- invariant that must hold no matter which entry point is used → `domain`
- sequence of a specific operation → `application`

### `infrastructure/product` — wiring domain ports to technology

```
infrastructure/product/
├── dataobject/     CategoryDO (anemic, 1:1 with the table)
├── mapper/         CategoryMapper (MyBatis-Plus BaseMapper)
├── converter/      CategoryConverter (Domain ↔ DO)
└── repository/     CategoryRepositoryImpl
```

`Category` and `CategoryDO` are separate because they change for different reasons: business rules vs table columns. Merging them would couple unrelated change.

`converter/` is the translator (UUID ↔ `CHAR(36)`, DO fields ↔ domain object). That cost keeps the domain unaware of storage.

`CategoryRepositoryImpl` is the only place that talks to MyBatis-Plus while implementing the domain port. Failures here are usually wiring (versions, config), not business rules.

### `infrastructure/common` and `infrastructure/security` — cross-cutting

```
infrastructure/common/
└── AuditMetaObjectHandler    fills createdAt / updatedAt / createdBy / updatedBy

infrastructure/security/
└── SecurityConfig            Spring Security filter chain
```

These are not under `product` because they serve the whole app. Future `Spu`, `Sku`, or `PurchaseOrder` DOs can reuse the same audit handler; every endpoint is protected by the same security chain.

Guideline: code that serves **one** bounded context stays in that context’s package; code that serves **many** goes in a project-level package.

### `interfaces/product` and `interfaces/mock` — entry points

```
interfaces/
├── product/    CategoryController  (real API)
└── mock/       MockController      (load-test ping, e.g. wrk / JMeter)
```

`mock` is its own package because it is not a business domain. Delete that package and no real feature code is affected.

### Request path (create a sub-category)

```
interfaces/product/CategoryController
    → application/product/CategoryService.createSubCategory()
        → domain/product/repository/CategoryRepository.findById()     [port]
            → infrastructure/product/repository/CategoryRepositoryImpl
                → mapper + converter (DO → Domain)
        → domain/product/model/Category.createSubCategory()           [rule]
        → repository.save(child)
            → converter (Domain → DO) + mapper.insert()
                → infrastructure/common/AuditMetaObjectHandler
```

Each hop only depends on what it should. When something breaks, the layer usually tells you whether it is a design issue (`domain`) or a wiring issue (`infrastructure` / `interfaces`).

---

## 中文

### 顶层四层：按「变化原因」划分，不是按技术功能划分

```
com.lsxuan.verp/
├── domain/            业务规则本身
├── application/       业务流程编排
├── infrastructure/    技术实现细节
└── interfaces/        外部访问入口
```

| 层 | 什么时候改 |
|---|---|
| `domain` | 业务规则变了 |
| `application` | 一次操作的调用顺序变了 |
| `infrastructure` | 技术选型变了（换库、换框架、换 Mapper） |
| `interfaces` | 对外协议变了（REST、gRPC、压测入口） |

依赖方向永远是：

```
interfaces → application → domain ← infrastructure
```

`domain` 在中心，不依赖任何其他层。

### `domain/product` —— 业务概念的「真身」

```
domain/product/
├── model/          Category（以及后续的 Spu、Sku 等）
└── repository/     CategoryRepository（只有方法签名）
```

**`model/`**：充血模型。`Category` 自己知道「最多 2 层」，通过私有构造器 + 静态工厂方法（`createTopLevel` / `createSubCategory`）强制执行。这个包不认识 MyBatis-Plus、不认识 Spring，是纯 Java 业务逻辑。

**`repository/`**：只放接口。`CategoryRepository` 定义「能存能取」，但不规定是 MySQL 还是别的存储。这是依赖倒置的落地点：领域层声明能力，基础设施层负责实现。

### `application/product` —— 业务流程的编排者

```
application/product/
└── CategoryService
```

`CategoryService` 负责 **按什么顺序调用谁、事务边界画在哪里**（`@Transactional` 标在这里）。它 **不判断** 「能不能建子分类」——判断权在 `Category`。

判断标准：

- 不管从哪个入口进来都必须成立的业务不变量 → `domain`
- 这一次具体操作该按什么顺序调用哪些对象 → `application`

### `infrastructure/product` —— 把领域接口接到具体技术

```
infrastructure/product/
├── dataobject/     CategoryDO（贫血，跟表一一对应）
├── mapper/         CategoryMapper（继承 MyBatis-Plus 的 BaseMapper）
├── converter/      CategoryConverter（领域对象 ↔ DO）
└── repository/     CategoryRepositoryImpl
```

`Category` 和 `CategoryDO` 必须分成两个类：前者因业务规则而改，后者因表结构而改。合成一个类会让两种毫不相关的改动互相牵连。

`converter/` 是翻译官（UUID ↔ `CHAR(36)`，DO 字段 ↔ 领域对象）。这笔转换成本换来的是领域层完全不必知道数据库怎么存。

`CategoryRepositoryImpl` 真正调用 MyBatis-Plus，同时实现领域层接口。这一层出问题，多半是接线（依赖版本、配置），而不是业务规则本身。

### `infrastructure/common` 与 `infrastructure/security` —— 横切基础设施

```
infrastructure/common/
└── AuditMetaObjectHandler    自动填充 createdAt / updatedAt / createdBy / updatedBy

infrastructure/security/
└── SecurityConfig            Spring Security 过滤链
```

它们故意不放在 `product` 下，因为服务的不只是 Category：以后的 Spu、Sku、PurchaseOrder 都可以复用同一套审计填充；所有接口都走同一套安全规则。

判断标准：只服务单一领域的放进该领域包；服务多个领域的横切能力放进项目级包。

### `interfaces/product` 与 `interfaces/mock` —— 外部世界的入口

```
interfaces/
├── product/    CategoryController  （真实业务接口）
└── mock/       MockController      （给 wrk / JMeter 用的压测入口）
```

`mock` 单独成包，因为它不是业务领域，只是技术验证工具。哪天不需要了，删掉这一个包，不会牵连真实业务代码。

### 一次请求怎么流经这些包（创建二级分类）

```
interfaces/product/CategoryController
    → application/product/CategoryService.createSubCategory()
        → domain/product/repository/CategoryRepository.findById()     【接口】
            → infrastructure/product/repository/CategoryRepositoryImpl
                → mapper + converter（DO → 领域对象）
        → domain/product/model/Category.createSubCategory()           【规则在这里执行】
        → repository.save(child)
            → converter（领域对象 → DO）+ mapper.insert()
                → infrastructure/common/AuditMetaObjectHandler
```

每一环只依赖它该依赖的东西。出问题时，层本身就能帮你判断：更像是设计问题（`domain`），还是接线问题（`infrastructure` / `interfaces`）。
