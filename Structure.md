# COMP5348 项目代码库结构

## 项目概述

这是一个多模块的分布式电子商务系统，包含四个独立的Spring Boot后端应用和两个前端实现（JS 与 TS 迁移版）。后端服务通过 REST API 进行通信；当前认证主链路采用 HTTPS + JWT，并由 TypeScript 前端接入。

## 系统架构图

```mermaid
graph TB
    subgraph "前端层"
        FE_JS[React Frontend JS - Port 3000]
        FE_TS[React Frontend TS - Port 3000]
    end

    subgraph "应用层"
        STORE[Store Application - Port 8080]
        BANK[Bank Application - Port 8081]
        DELIVERY[Delivery Application - Port 8082]
        EMAIL[Email Application - Port 8083]
    end

    subgraph "数据层"
        DB[(PostgreSQL Database)]
    end

    FE_JS --> STORE
    FE_TS --> STORE
    STORE -.-> DELIVERY
    STORE -.-> BANK
    STORE -.-> EMAIL

    STORE --> DB
    BANK --> DB
    DELIVERY --> DB
    EMAIL --> DB
```

## 模块详细说明

### 1. Store Application (端口 8080)
**包路径**: `com.comp5348.practice9.group5.store`

**控制器层**:
- [`AuthController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/AuthController.java) - JWT 注册、登录、刷新与登出
- [`InventoryController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/InventoryController.java) - 库存管理
- [`MeOrderController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/MeOrderController.java) - 当前登录用户订单接口
- [`MePaymentController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/MePaymentController.java) - 当前登录用户支付接口
- [`MeUserController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/MeUserController.java) - 当前登录用户资料接口
- [`OrderController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/OrderController.java) - 订单处理（保留既有服务间回调）
- [`PaymentController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/PaymentController.java) - 支付管理（兼容既有接口）
- [`ProductController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/ProductController.java) - 商品管理
- [`UserController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/UserController.java) - 既有用户接口
- [`WarehouseController`](store_application/src/main/java/com/comp5348/practice9/group5/store/controller/WarehouseController.java) - 仓库管理

**安全层**:
- [`SecurityConfig`](store_application/src/main/java/com/comp5348/practice9/group5/store/security/SecurityConfig.java) - Spring Security 与 CORS 配置
- [`JwtAuthenticationFilter`](store_application/src/main/java/com/comp5348/practice9/group5/store/security/JwtAuthenticationFilter.java) - Bearer Token 认证过滤器
- [`JwtService`](store_application/src/main/java/com/comp5348/practice9/group5/store/security/JwtService.java) - Access/Refresh Token 生成与解析

**主要模型**:
- [`User`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/User.java) - 用户实体（含 refresh token 会话字段）
- [`Product`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/Product.java) - 商品实体
- [`Order`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/Order.java) - 订单实体
- [`Payment`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/Payment.java) - 支付实体
- [`Inventory`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/Inventory.java) - 库存实体
- [`Warehouse`](store_application/src/main/java/com/comp5348/practice9/group5/store/model/Warehouse.java) - 仓库实体

### 2. Bank Application (端口 8081)
**包路径**: `com.comp5348.bank`

**控制器层**:
- [`AccountController`](bank_application/src/main/java/com/comp5348/bank/controller/AccountController.java) - 账户管理
- [`CustomerController`](bank_application/src/main/java/com/comp5348/bank/controller/CustomerController.java) - 客户管理
- [`TransactionRecordController`](bank_application/src/main/java/com/comp5348/bank/controller/TransactionRecordController.java) - 交易记录

**主要模型**:
- [`Customer`](bank_application/src/main/java/com/comp5348/bank/model/Customer.java) - 银行客户
- [`Account`](bank_application/src/main/java/com/comp5348/bank/model/Account.java) - 银行账户
- [`TransactionRecord`](bank_application/src/main/java/com/comp5348/bank/model/TransactionRecord.java) - 交易记录

### 3. Delivery Application (端口 8082)
**包路径**: `com.example.delivery_application`

**控制器层**:
- [`DeliveryController`](delivery_application/src/main/java/com/example/delivery_application/controller/DeliveryController.java) - 配送管理

**主要模型**:
- [`Delivery`](delivery_application/src/main/java/com/example/delivery_application/model/Delivery.java) - 配送实体

### 4. Email Application (端口 8083)
**包路径**: `com.example.email_application`

**控制器层**:
- [`EmailController`](email_application/src/main/java/com/example/email_application/controller/EmailController.java) - 邮件管理

**主要模型**:
- [`Email`](email_application/src/main/java/com/example/email_application/model/Email.java) - 邮件实体

### 5. Frontend Applications (端口 3000)
**技术栈**: React 18.3.1

**JavaScript 前端主要页面**:
- [`Login`](store-app-frontend/src/pages/auth/Login/Login.js) - 登录页面
- [`Register`](store-app-frontend/src/pages/auth/Register/Register.js) - 注册页面
- [`Product`](store-app-frontend/src/pages/product/product.js) - 商品页面
- [`Order List`](store-app-frontend/src/pages/order/order_list.js) - 订单列表
- [`Order Info`](store-app-frontend/src/pages/order/order_info.js) - 订单详情
- [`Payment Info`](store-app-frontend/src/pages/payment/payment_info.js) - 支付信息
- [`User Profile`](store-app-frontend/src/pages/user/profile.js) - 用户资料

**TypeScript 前端主要页面**:
- [`Login`](store-app-frontend-ts/src/pages/auth/Login/Login.tsx) - JWT 登录页面
- [`Register`](store-app-frontend-ts/src/pages/auth/Register/Register.tsx) - JWT 注册页面
- [`ProductList`](store-app-frontend-ts/src/pages/product/ProductList.tsx) - 商品列表
- [`ProductDetail`](store-app-frontend-ts/src/pages/product/ProductDetail.tsx) - 商品详情
- [`OrderList`](store-app-frontend-ts/src/pages/order/OrderList.tsx) - 当前用户订单列表
- [`OrderInfo`](store-app-frontend-ts/src/pages/order/OrderInfo.tsx) - 下单确认页面
- [`PaymentInfo`](store-app-frontend-ts/src/pages/payment/PaymentInfo.tsx) - 当前用户支付页面
- [`Profile`](store-app-frontend-ts/src/pages/user/Profile.tsx) - 当前用户资料页面

**TypeScript 前端服务层**:
- [`authService.ts`](store-app-frontend-ts/src/services/authService.ts) - JWT 登录、刷新、登出
- [`sessionUtil.ts`](store-app-frontend-ts/src/services/sessionUtil.ts) - access token / user 会话管理
- [`userService.ts`](store-app-frontend-ts/src/services/userService.ts) - `/store/auth/**` 与 `/store/me/info`
- [`orderService.ts`](store-app-frontend-ts/src/services/orderService.ts) - `/store/me/orders`
- [`paymentService.ts`](store-app-frontend-ts/src/services/paymentService.ts) - `/store/me/orders/{orderId}/payments`

## 数据库关系

系统使用PostgreSQL数据库，主要表关系如下：

> 注意：本项目是 4 个独立的 Spring Boot 服务，每个服务使用**独立的 PostgreSQL 数据库**（见各服务 `application.properties` 里的 `spring.datasource.url`）。
> 因此同一服务内可以有外键约束；跨服务的数据关联仅通过 **ID 字段**实现（无跨库外键）。

### Store Application（DB: `comp5348_assignment_2`）

```mermaid
erDiagram
    users ||--o{ orders : places
    product ||--o{ orders : contains
    product ||--o{ inventory : stocked_in
    warehouse ||--o{ inventory : stores
    orders ||--o{ inventory_transaction : triggers
    inventory ||--o{ inventory_transaction : records
    orders ||--o| payment : pays
    orders ||--o| refund : may_have
```

### Bank Application（DB: `bank_application`）

```mermaid
erDiagram
    customer ||--o{ account : owns
    account o|--o{ transaction_record : from_account
    account o|--o{ transaction_record : to_account
```

### Delivery Application（DB: `delivery_application`）

- 表：`delivery`
- 关键字段：`delivery.order_id`（逻辑关联到 Store 的 `orders.id`，无跨库外键）

### Email Application（DB: `email_application`）

- 表：`email`
- 关键字段：`email.delivery_id`（逻辑关联到 Delivery 的 `delivery.id`，无跨库外键）

跨服务逻辑关联（仅 ID，不是外键）：
- `payment.transaction_record_id` -> `bank_application.transaction_record.id`
- `payment.from_account_id` -> `bank_application.account.id`
- `refund.transaction_record_id` -> `bank_application.transaction_record.id`

## 跨应用通信

应用程序间通过以下方式进行通信：

1. **REST API调用**: 前端通过 HTTP 请求与后端服务通信
2. **JWT 认证**: TS 前端通过 access token + refresh token 访问 `store_application`
3. **服务间调用**: Store、Delivery、Bank、Email 之间通过 HTTPS REST 调用互联

## 技术栈

- **后端**: Spring Boot, Gradle, JPA/Hibernate, Spring Security, JJWT
- **前端**: React, Axios, React Router, TypeScript
- **数据库**: PostgreSQL
- **构建工具**: Gradle (后端), npm (前端)
- **Java版本**: 17
