# HTTPS升级测试用例（精简版）

- **项目**: COMP-5348 电子商务微服务系统
- **分支**: HTTPS-Upgrade
- **日期**: 2026-02-22
- **范围**: 仅保留**单元测试**与**集成测试**，不包含 E2E。

## 精简原则

- 删除按服务/按接口重复验证同一行为的用例。
- 删除实现细节级（过度依赖内部实现步骤）的用例。
- 保留能覆盖 HTTPS 升级核心风险的最小集合：
  - SSL 配置是否生效
  - 服务间调用是否统一使用 HTTPS
  - CORS 是否与 HTTPS 前端匹配
  - 前端默认 API 地址是否为 HTTPS
  - 关键业务链路在 HTTPS 下是否可用/可回滚

---

# 一、单元测试用例

## UT-BE-001 HTTPConfig Bean 可用性（Store/Delivery）
- **类型**: 后端单元测试
- **目标**: 验证 `HTTPConfig` 能创建可用 `RestTemplate`，并使用 `HttpComponentsClientHttpRequestFactory`。
- **覆盖文件**:
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/util/HTTPConfig.java`
  - `delivery_application/src/main/java/com/example/delivery_application/util/HTTPConfig.java`
- **预期结果**:
  - Bean 创建成功，不为 `null`
  - RequestFactory 类型正确

## UT-BE-002 服务间 URL 统一使用 HTTPS
- **类型**: 后端单元测试
- **目标**: 验证服务间外部调用 URL 全部使用 `https://`，无 `http://` 残留。
- **覆盖文件**:
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/service/PaymentService.java`
  - `delivery_application/src/main/java/com/example/delivery_application/service/DeliveryService.java`
- **预期结果**:
  - PaymentService 的 Bank/Delivery 调用均为 HTTPS
  - DeliveryService 的 Store/Email 调用均为 HTTPS

## UT-BE-003 CORS Origin 配置正确
- **类型**: 后端单元测试
- **目标**: 验证 Store Controller 的 `@CrossOrigin` 已统一为 `https://localhost:3000`。
- **覆盖文件**:
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/UserController.java`
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/ProductController.java`
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/PaymentController.java`
  - `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/OrderController.java`
- **预期结果**:
  - 目标 Controller 注解 origin 为 `https://localhost:3000`
  - 不出现 `http://localhost:3000`

## UT-FE-001 JS 前端默认 baseURL 为 HTTPS
- **类型**: 前端单元测试
- **目标**: 验证 `store-app-frontend` 的 Axios 默认 `baseURL` 为 `https://localhost:8080`。
- **覆盖文件**:
  - `store-app-frontend/src/http-common.js`
- **预期结果**:
  - 默认 baseURL 为 HTTPS 地址
  - 现有 JSON 请求头保持不变

## UT-FE-002 TS 前端 baseURL 默认值与环境覆盖
- **类型**: 前端单元测试
- **目标**: 验证 TS 客户端默认使用 HTTPS，且可被 `REACT_APP_API_BASE_URL` 覆盖。
- **覆盖文件**:
  - `store-app-frontend-ts/src/http-common.ts`
  - `store-app-frontend-ts/src/http-common.test.ts`
- **预期结果**:
  - 未设置环境变量时为 `https://localhost:8080`
  - 设置环境变量时使用环境变量值

---

# 二、集成测试用例

## IT-BE-001 四服务 HTTPS 启动与健康检查
- **类型**: 后端集成测试
- **目标**: 验证 Store/Bank/Delivery/Email 均以 HTTPS 提供服务。
- **测试步骤（示例）**:
  - 启动四个服务
  - 执行 `curl -k https://localhost:8080/actuator/health`
  - 执行 `curl -k https://localhost:8081/actuator/health`
  - 执行 `curl -k https://localhost:8082/actuator/health`
  - 执行 `curl -k https://localhost:8083/actuator/health`
- **预期结果**:
  - 四个接口均返回成功响应（2xx）

## IT-BE-002 支付主链路 HTTPS（Store -> Bank -> Delivery）
- **类型**: 后端集成测试
- **目标**: 验证创建支付流程中，Store 能通过 HTTPS 成功调用 Bank 与 Delivery。
- **预期结果**:
  - Payment 创建成功
  - 无 SSL 握手异常
  - 相关订单/支付状态按业务预期更新

## IT-BE-003 Delivery 回调链路 HTTPS（Delivery -> Store/Email）
- **类型**: 后端集成测试
- **目标**: 验证 Delivery 在状态推进时可通过 HTTPS 回调 Store 并调用 Email。
- **预期结果**:
  - Store 订单配送状态被更新
  - Email 创建调用成功
  - 全程无 SSL 握手异常

## IT-BE-004 失败回滚链路 HTTPS
- **类型**: 后端集成测试
- **目标**: 验证当 Delivery 创建失败时，Store 能通过 HTTPS 触发 Bank 退款回滚。
- **预期结果**:
  - 退款调用成功
  - 订单与支付状态回滚到预期值
  - 无 SSL 握手异常

## IT-BE-005 CORS 预检通过与拒绝
- **类型**: 后端集成测试
- **目标**: 验证 Store 对 HTTPS 前端放行、对 HTTP 来源拒绝。
- **测试输入**:
  - `Origin: https://localhost:3000`
  - `Origin: http://localhost:3000`
- **预期结果**:
  - HTTPS 来源返回正确 `Access-Control-Allow-Origin`
  - HTTP 来源不返回该允许头（或被策略拒绝）

## IT-FE-001 前端 API 客户端 HTTPS 连通
- **类型**: 前端集成测试
- **目标**: 验证前端客户端在 HTTPS baseURL 下可成功访问 Store 一个代表性 API（如产品列表）。
- **预期结果**:
  - 请求成功发往 `https://localhost:8080`
  - 返回业务数据，无证书或混合内容错误

---

## 不再保留的用例类型（已删减）

- 同一行为按 4 个服务分别重复的 SSL 启动/加载用例。
- 对 `TrustAllStrategy`、`NoopHostnameVerifier` 等内部构建步骤逐条拆分的实现细节用例。
- 前端按每个业务 API（产品/订单/用户/支付）重复验证 HTTPS 的用例。
- 浏览器交互级证书提示、混合内容等更偏 E2E 的手工场景用例。
