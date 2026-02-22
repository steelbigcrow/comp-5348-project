# HTTPS 升级指南

## 1. 概述

本项目当前所有服务均通过 HTTP 明文协议通信，存在数据窃听、篡改等安全风险。本指南说明如何将 4 个 Spring Boot 后端服务和 2 个 React 前端从 HTTP 升级到 HTTPS。

### 涉及的服务

| 服务 | 端口 | 说明 |
|------|------|------|
| Store Application | 8080 | 主应用，调用 Bank/Delivery API |
| Bank Application | 8081 | 银行支付服务 |
| Delivery Application | 8082 | 配送服务，调用 Store/Email API |
| Email Application | 8083 | 邮件服务 |
| React 前端 (JS) | 3000 | JavaScript 版本前端 |
| React 前端 (TS) | 3000 | TypeScript 版本前端 |

### 服务间调用关系

```
前端 (3000) ──> Store (8080)
Store (8080) ──> Bank (8081)        # PaymentService: 支付/退款
Store (8080) ──> Delivery (8082)    # PaymentService: 创建/取消配送
Delivery (8082) ──> Store (8080)    # DeliveryService: 更新订单状态
Delivery (8082) ──> Email (8083)    # DeliveryService: 发送邮件通知
```

## 2. 前置条件

- JDK 17+（包含 `keytool` 工具）
- Node.js 和 npm
- Store/Delivery 需要添加 Apache HttpClient 5 依赖（用于 RestTemplate SSL 支持，Spring Boot 3.x 不建议使用 HttpClient 4.x）

## 3. SSL 证书生成

### 3.1 开发环境：使用 keytool 生成自签名证书

```bash
# Store Application
keytool -genkeypair -alias store-app -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore store_application/src/main/resources/keystore.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=localhost, OU=Dev, O=COMP5348, L=Sydney, ST=NSW, C=AU" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"

# Bank Application
keytool -genkeypair -alias bank-app -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore bank_application/src/main/resources/keystore.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=localhost, OU=Dev, O=COMP5348, L=Sydney, ST=NSW, C=AU" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"

# Delivery Application
keytool -genkeypair -alias delivery-app -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore delivery_application/src/main/resources/keystore.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=localhost, OU=Dev, O=COMP5348, L=Sydney, ST=NSW, C=AU" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"

# Email Application
keytool -genkeypair -alias email-app -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore email_application/src/main/resources/keystore.p12 \
  -validity 365 -storepass changeit \
  -dname "CN=localhost, OU=Dev, O=COMP5348, L=Sydney, ST=NSW, C=AU" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"
```

> **说明**：`SAN` 扩展是必须项（尤其是现代浏览器/HTTP 客户端），仅设置 `CN=localhost` 可能仍触发证书主机名校验错误。

### 3.2 生产环境

生产环境应使用 CA（如 Let's Encrypt）签发的证书，而非自签名证书。

## 4. Spring Boot 后端 HTTPS 配置

在每个服务的 `application.properties` 中添加 SSL 配置。

### 4.1 Store Application

文件：`store_application/src/main/resources/application.properties`

```properties
# SSL 配置
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=store-app
```

### 4.2 Bank Application

文件：`bank_application/src/main/resources/application.properties`

```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=bank-app
```

### 4.3 Delivery Application

文件：`delivery_application/src/main/resources/application.properties`

```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=delivery-app
```

### 4.4 Email Application

文件：`email_application/src/main/resources/application.properties`

```properties
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=changeit
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=email-app
```

> **注意**：配置 SSL 后，服务将只接受 HTTPS 请求，HTTP 请求将被拒绝。

## 5. RestTemplate SSL 配置

Store Application 和 Delivery Application 各有一个 `HTTPConfig.java`，通过 `RestTemplate` 调用其他服务，需要配置信任自签名证书。

### 5.1 添加 Gradle 依赖

在 `store_application/build.gradle` 和 `delivery_application/build.gradle` 中添加：

```groovy
implementation 'org.apache.httpcomponents.client5:httpclient5'
```

### 5.2 Store Application

文件：`store_application/src/main/java/com/comp5348/practice9/group5/store/util/HTTPConfig.java`

替换为：

```java
package com.comp5348.practice9.group5.store.util;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.net.ssl.SSLContext;

@Configuration
public class HTTPConfig {
    @Bean
    public RestTemplate restTemplate() throws Exception {
        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(TrustAllStrategy.INSTANCE)
                .build();

        SSLConnectionSocketFactory socketFactory = new SSLConnectionSocketFactory(
                sslContext,
                NoopHostnameVerifier.INSTANCE
        );

        HttpClient httpClient = HttpClients.custom()
                .setSSLSocketFactory(socketFactory)
                .build();

        return new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));
    }
}
```

### 5.3 Delivery Application

文件：`delivery_application/src/main/java/com/example/delivery_application/util/HTTPConfig.java`

替换为同样的 SSL 版本（仅 package 不同）：

```java
package com.example.delivery_application.util;
// 其余 import 和实现与 5.2 完全相同
```

> **警告**：`TrustAllStrategy.INSTANCE` 与 `NoopHostnameVerifier.INSTANCE` 仅适用于开发环境。

## 6. CORS 配置更新

Store Application 的多个 Controller 配置了 CORS，需要将 origin 从 HTTP 更新为 HTTPS。

需要修改的文件（均位于 `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/` 下）：

| 文件 | CORS 位置 |
|------|-----------|
| `UserController.java` | 类级别 + 方法级别（第89行） |
| `ProductController.java` | 类级别 |
| `PaymentController.java` | 类级别 |
| `OrderController.java` | 类级别 |

将所有 `@CrossOrigin` 注解更新：

```java
// 修改前
@CrossOrigin(origins = "http://localhost:3000")

// 修改后
@CrossOrigin(origins = "https://localhost:3000")
```

> **注意**：若 CORS 改为 `https://localhost:3000`，前端开发服务器也必须以 HTTPS 启动（例如设置 `HTTPS=true` 后执行 `npm start`）。

## 7. 服务间通信 URL 更新

### 7.1 Store Application - PaymentService

文件：`store_application/src/main/java/com/comp5348/practice9/group5/store/service/PaymentService.java`

需要修改 4 处硬编码 URL：

| 方法 | 行号 | 修改前 | 修改后 |
|------|------|--------|--------|
| `createTransfer()` | 126 | `"http://localhost:8081/"` | `"https://localhost:8081/"` |
| `createDelivery()` | 167 | `"http://localhost:8082/"` | `"https://localhost:8082/"` |
| `cancelDelivery()` | 257 | `"http://localhost:8082/"` | `"https://localhost:8082/"` |
| `refundTransfer()` | 291 | `"http://localhost:8081/"` | `"https://localhost:8081/"` |

### 7.2 Delivery Application - DeliveryService

文件：`delivery_application/src/main/java/com/example/delivery_application/service/DeliveryService.java`

需要修改 2 处硬编码 URL：

| 方法 | 行号 | 修改前 | 修改后 |
|------|------|--------|--------|
| `updateOrder()` | 174 | `"http://localhost:8080/"` | `"https://localhost:8080/"` |
| `createEmail()` | 223 | `"http://localhost:8083/"` | `"https://localhost:8083/"` |

## 8. 前端配置更新

### 8.1 JavaScript 版本（store-app-frontend）

文件：`store-app-frontend/src/http-common.js`

```javascript
// 修改前
export default axios.create({
    baseURL: "http://127.0.0.1:8080",
    ...
});

// 修改后（建议与证书主机名保持一致）
export default axios.create({
    baseURL: "https://localhost:8080",
    ...
});
```

### 8.2 TypeScript 版本（store-app-frontend-ts）

文件：`store-app-frontend-ts/src/http-common.ts`

```typescript
// 修改前
const baseURL = process.env.REACT_APP_API_BASE_URL || 'http://127.0.0.1:8080';

// 修改后（建议与证书主机名保持一致）
const baseURL = process.env.REACT_APP_API_BASE_URL || 'https://localhost:8080';
```

同时更新测试文件 `store-app-frontend-ts/src/http-common.test.ts`：

```typescript
// 修改前
const DEFAULT_BASE_URL = 'http://127.0.0.1:8080';

// 修改后
const DEFAULT_BASE_URL = 'https://localhost:8080';
```

### 8.3 浏览器自签名证书处理

使用自签名证书时，浏览器会显示安全警告：

1. 先在浏览器中直接访问 `https://localhost:8080`
2. 点击"高级"→"继续访问"接受自签名证书
3. 之后前端的 API 请求才能正常工作

## 9. 测试与验证

### 9.1 验证后端 HTTPS

```bash
# -k 参数跳过自签名证书验证
# 使用 /actuator/health 可避免业务接口参数导致的 400/405 干扰
curl -k https://localhost:8080/actuator/health
curl -k https://localhost:8081/actuator/health
curl -k https://localhost:8082/actuator/health
curl -k https://localhost:8083/actuator/health
```

### 9.2 验证服务间通信

1. 通过 Store 发起支付请求，确认能通过 HTTPS 调用 Bank 和 Delivery
2. 等待配送流程，确认 Delivery 能回调 Store 更新订单状态
3. 确认 Delivery 能调用 Email 发送通知
4. 检查各服务日志，确认无 SSL 握手错误

### 9.3 验证前端

1. 设置前端开发服务器使用 HTTPS（如 `HTTPS=true npm start`）
2. 浏览器先访问 `https://localhost:8080` 接受自签名证书
3. 访问前端页面（`https://localhost:3000`），确认商品列表、订单、支付功能正常
4. F12 检查 Network 面板确认所有请求均为 HTTPS

## 10. 需要修改的文件清单

| 文件路径 | 修改内容 |
|----------|----------|
| `store_application/src/main/resources/application.properties` | 添加 SSL 配置 |
| `bank_application/src/main/resources/application.properties` | 添加 SSL 配置 |
| `delivery_application/src/main/resources/application.properties` | 添加 SSL 配置 |
| `email_application/src/main/resources/application.properties` | 添加 SSL 配置 |
| `store_application/build.gradle` | 添加 `httpclient5` 依赖 |
| `delivery_application/build.gradle` | 添加 `httpclient5` 依赖 |
| `.../store/util/HTTPConfig.java` | RestTemplate SSL 配置 |
| `.../delivery_application/util/HTTPConfig.java` | RestTemplate SSL 配置 |
| `.../store/controller/UserController.java` | CORS `http` → `https` |
| `.../store/controller/ProductController.java` | CORS `http` → `https` |
| `.../store/controller/PaymentController.java` | CORS `http` → `https` |
| `.../store/controller/OrderController.java` | CORS `http` → `https` |
| `.../store/service/PaymentService.java` | 4处 URL `http` → `https` |
| `.../delivery_application/service/DeliveryService.java` | 2处 URL `http` → `https` |
| `store-app-frontend/src/http-common.js` | baseURL `http` → `https`（并建议 `127.0.0.1` → `localhost`） |
| `store-app-frontend-ts/src/http-common.ts` | baseURL `http` → `https`（并建议 `127.0.0.1` → `localhost`） |
| `store-app-frontend-ts/src/http-common.test.ts` | 测试URL `http` → `https` |

## 11. 常见问题

**Q: 启动服务报 `SSLException: No available certificate`**
检查 `keystore.p12` 是否在 `src/main/resources/` 下，`key-alias` 是否与 keytool 的 `-alias` 一致。

**Q: 服务间调用报 `SSLHandshakeException`**
确认 `HTTPConfig.java` 已配置信任自签名证书（第5节），并已添加 Apache HttpClient 5 依赖。

**Q: 前端报 `ERR_CERT_AUTHORITY_INVALID`**
先在浏览器直接访问 `https://localhost:8080`，手动接受自签名证书后再使用前端。

**Q: 前端报 `ERR_CERT_COMMON_NAME_INVALID`**
确认证书生成命令包含 `-ext "SAN=dns:localhost,ip:127.0.0.1"`，并尽量让前端 API 地址使用 `https://localhost:8080`。

**Q: CORS 错误 `Access-Control-Allow-Origin`**
确认所有 Controller 的 `@CrossOrigin` 已从 `http://localhost:3000` 更新为 `https://localhost:3000`（第6节），并确认前端是通过 `https://localhost:3000` 启动。
