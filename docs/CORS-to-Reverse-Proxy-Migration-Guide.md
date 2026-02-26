# 从 CORS 迁移到反向代理方案

## 1. 概述

本项目当前采用 **CORS（跨域资源共享）** 方案处理前端与后端之间的跨域通信。本文档说明如何将架构迁移为 **Nginx 反向代理** 方案，从而消除跨域问题、提升安全性并简化前端配置。

### 1.1 当前架构（CORS）

```
浏览器 (https://localhost:3000)
   │
   │  跨域请求（需要 CORS 头）
   ▼
Store API (https://localhost:8080)
```

- 前端运行在 `https://localhost:3000`，直接请求 `https://localhost:8080`
- 浏览器发起跨域请求，后端通过 `@CrossOrigin` 注解返回 CORS 响应头
- 相关 Controller 需要单独配置 CORS

### 1.2 目标架构（反向代理）

```
浏览器 (https://localhost:3000)
   │
   │  同源请求（无需 CORS）
   ▼
Nginx (https://localhost:3000)
   ├── /           → React 静态文件
   ├── /store/     → Store API (https://localhost:8080)
   ├── /bank/      → Bank API (https://localhost:8081)
   ├── /delivery/  → Delivery API (https://localhost:8082)
   └── /email/     → Email API (https://localhost:8083)
```

- Nginx 统一监听 `https://localhost:3000`
- 前端静态文件和 API 请求通过同一个域名访问
- 浏览器认为所有请求都是同源的，不再触发 CORS

### 1.3 为什么要迁移

| 对比项 | CORS 方案 | 反向代理方案 |
|--------|-----------|-------------|
| 跨域配置 | 每个 Controller 需要 `@CrossOrigin` | 不需要，同源访问 |
| 预检请求 | 跨域且非简单请求会触发 OPTIONS 预检 | 同源场景下通常无 CORS 预检 |
| 安全性 | 暴露后端真实地址和端口 | 后端隐藏在代理后面 |
| 前端配置 | 需要配置不同的 API 地址 | 使用相对路径即可 |
| 维护成本 | 新增 Controller 需记得加 CORS | 一次配置，统一管理 |

## 2. 前置条件

- Nginx 已安装（`nginx -v` 验证）
- 现有 HTTPS 证书文件（可复用项目中已有的自签名证书，或从 `keystore.p12` 导出）
- 所有后端服务正常运行在各自端口
- 若采用“开发模式反代 React Dev Server”，需为前端启用 HTTPS（例如在 `store-app-frontend/.env` 中设置 `HTTPS=true`）

## 3. 迁移步骤

### 步骤 1：准备 SSL 证书文件

Nginx 需要 PEM 格式的证书。从现有的 `keystore.p12` 导出：

```bash
# 导出证书
keytool -exportcert -alias store-app \
  -keystore store_application/src/main/resources/keystore.p12 \
  -storepass changeit -rfc -file nginx-cert.pem

# 导出私钥（通过 openssl）
openssl pkcs12 -in store_application/src/main/resources/keystore.p12 \
  -nocerts -nodes -out nginx-key.pem -passin pass:changeit
```

或者直接为 Nginx 生成新的自签名证书：

```bash
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout nginx-key.pem -out nginx-cert.pem \
  -subj "/CN=localhost" \
  -addext "subjectAltName=DNS:localhost,IP:127.0.0.1"
```

### 步骤 2：创建 Nginx 配置文件

在项目根目录创建 `nginx.conf`：

```nginx
worker_processes 1;

events {
    worker_connections 1024;
}

http {
    include       mime.types;
    default_type  application/octet-stream;

    server {
        listen 3000 ssl;
        server_name localhost;

        ssl_certificate     /path/to/nginx-cert.pem;
        ssl_certificate_key /path/to/nginx-key.pem;

        # 前端静态文件（生产模式，使用 build 产物）
        location / {
            root /path/to/store-app-frontend/build;
            index index.html;
            try_files $uri $uri/ /index.html;
        }

        # Store API 代理
        location /store/ {
            proxy_pass https://localhost:8080;
            proxy_ssl_verify off;          # 开发环境：跳过自签名证书验证
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
        }

        # Bank API 代理（如前端需要直接访问）
        location /bank/ {
            proxy_pass https://localhost:8081;
            proxy_ssl_verify off;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }

        # Delivery API 代理（如前端需要直接访问）
        location /delivery/ {
            proxy_pass https://localhost:8082;
            proxy_ssl_verify off;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }

        # Email API 代理（如前端需要直接访问）
        location /email/ {
            proxy_pass https://localhost:8083;
            proxy_ssl_verify off;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
        }
    }
}
```

> **说明**：当前前端只调用 Store API（`/store/` 路径），Bank/Delivery/Email 的代理规则为可选项，按需启用。

### 步骤 3：开发模式配置（可选）

开发时前端使用 `react-scripts start`（端口 3001），Nginx 代理到开发服务器：

```nginx
        # 开发模式：代理到 React 开发服务器
        location / {
            proxy_pass https://localhost:3001;
            proxy_ssl_verify off;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header Upgrade $http_upgrade;        # 支持 WebSocket（热更新）
            proxy_set_header Connection "upgrade";
        }
```

此时前端开发服务器改为监听 3001 端口，并启用 HTTPS：

```bash
# store-app-frontend/.env
PORT=3001
HTTPS=true
```

> 若不启用 HTTPS，则将 `proxy_pass https://localhost:3001;` 改为 `proxy_pass http://localhost:3001;`，并删除 `proxy_ssl_verify off;`。

### 步骤 4：修改前端 — 移除跨域 API 地址

**JS 版本** — `store-app-frontend/src/http-common.js`：

```javascript
// 修改前
const baseURL = process.env.REACT_APP_API_BASE_URL || "https://localhost:8080";

// 修改后（使用相对路径，请求自动发往同源的 Nginx）
const baseURL = "";
```

```javascript
// 修改前
export default axios.create({
    baseURL,
    headers: {
        "Content-type": "application/json",
        "Access-Control-Allow-Origin": "*"       // ← 删除此行
    }
});

// 修改后
export default axios.create({
    baseURL,
    headers: {
        "Content-type": "application/json"
    }
});
```

**TS 版本** — `store-app-frontend-ts/src/http-common.ts`：

```typescript
// 修改前
const baseURL = process.env.REACT_APP_API_BASE_URL || 'https://localhost:8080';

// 修改后
const baseURL = '';
```

**环境变量文件** — `.env`（并同步更新 `.env.example`）：

```bash
# 修改前
REACT_APP_API_BASE_URL=https://localhost:8080

# 修改后（删除或留空）
REACT_APP_API_BASE_URL=
```

> **说明**：前端的 API 调用路径（如 `/store/users/login`）无需修改，因为它们已经是相对路径，与 Nginx 的 `location /store/` 规则天然匹配。

### 步骤 5：移除后端 CORS 配置

从所有 Controller 中删除 `@CrossOrigin` 注解：

**涉及文件**（均在 `store_application/src/main/java/.../controller/` 下）：

| 文件 | 要删除的内容 |
|------|-------------|
| `OrderController.java` | 类级别 `@CrossOrigin(...)` |
| `PaymentController.java` | 类级别 `@CrossOrigin(...)` |
| `ProductController.java` | 类级别 `@CrossOrigin(...)` |
| `UserController.java` | 类级别 + `getUserInfo()` 方法级别 `@CrossOrigin(...)` |

同时可以从 `application.properties` 中移除 CORS 相关配置：

```properties
# 删除此行
app.cors.allowed-origin=${APP_CORS_ALLOWED_ORIGIN:https://localhost:3000}
```

并同步清理示例环境变量，避免误导后续配置：

```bash
# store_application/.env.example 中删除
APP_CORS_ALLOWED_ORIGIN=https://localhost:3000
```

由于 CORS 将被移除，相关测试也需要同步调整（删除或改写为“同源代理可用性”验证）：

- `store_application/src/test/java/com/comp5348/practice9/group5/store/controller/CrossOriginHttpsConfigTest.java`
- `store_application/src/test/java/com/comp5348/practice9/group5/store/controller/CorsPreflightIntegrationTest.java`

### 步骤 6：启动与验证

```bash
# 1. 构建前端（生产模式）
cd store-app-frontend && npm run build

# 2. 启动 Nginx
nginx -c /absolute/path/to/nginx.conf

# 3. 确保所有后端服务已启动（端口 8080-8083）

# 4. 浏览器访问
#    https://localhost:3000          → 前端页面
#    https://localhost:3000/store/... → 被代理到 Store API
```

**验证清单**：

- [ ] 访问 `https://localhost:3000` 能正常加载前端页面
- [ ] 前端登录、商品列表、下单、支付功能正常
- [ ] F12 Network 面板中所有 API 请求的 URL 都是 `https://localhost:3000/store/...`
- [ ] 没有任何跨域导致的 CORS 错误；同源请求下不再出现 CORS 预检
- [ ] 后端日志中无 CORS 相关警告

## 4. 需要修改的文件清单

| 文件 | 操作 | 说明 |
|------|------|------|
| `nginx.conf`（新建） | 新增 | Nginx 反向代理配置 |
| `store-app-frontend/src/http-common.js` | 修改 | `baseURL` 改为空字符串，删除 `Access-Control-Allow-Origin` 头 |
| `store-app-frontend-ts/src/http-common.ts` | 修改 | `baseURL` 改为空字符串 |
| `store-app-frontend/.env` | 修改 | 删除或清空 `REACT_APP_API_BASE_URL` |
| `store-app-frontend-ts/.env` | 修改 | 删除或清空 `REACT_APP_API_BASE_URL` |
| `store-app-frontend/.env.example` | 修改 | 删除或清空 `REACT_APP_API_BASE_URL`（保持模板一致） |
| `store-app-frontend-ts/.env.example` | 修改 | 删除或清空 `REACT_APP_API_BASE_URL`（保持模板一致） |
| `.../controller/OrderController.java` | 修改 | 删除 `@CrossOrigin` |
| `.../controller/PaymentController.java` | 修改 | 删除 `@CrossOrigin` |
| `.../controller/ProductController.java` | 修改 | 删除 `@CrossOrigin` |
| `.../controller/UserController.java` | 修改 | 删除 2 处 `@CrossOrigin` |
| `.../application.properties`（Store） | 修改 | 删除 `app.cors.allowed-origin` |
| `store_application/.env.example` | 修改 | 删除 `APP_CORS_ALLOWED_ORIGIN` |
| `store_application/src/test/java/com/comp5348/practice9/group5/store/controller/CrossOriginHttpsConfigTest.java` | 修改或删除 | 旧的 CORS 注解断言将不再适用 |
| `store_application/src/test/java/com/comp5348/practice9/group5/store/controller/CorsPreflightIntegrationTest.java` | 修改或删除 | 旧的 CORS 预检断言将不再适用 |

## 5. 注意事项

1. **服务间通信不受影响**：Store → Bank、Store → Delivery 等后端之间的 HTTPS 调用不经过 Nginx，保持现有方式不变。
2. **开发与生产的区别**：开发环境可让 Nginx 代理到 React 开发服务器（步骤 3）；生产环境直接由 Nginx 托管 `build/` 静态文件。
3. **`proxy_ssl_verify off`**：仅适用于开发环境的自签名证书。生产环境应使用 CA 签发的证书并开启验证。
4. **回退方案**：如果迁移过程中遇到问题，只需停止 Nginx、恢复前端 `baseURL` 和后端 `@CrossOrigin` 即可回退到 CORS 方案。
