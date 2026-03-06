# 前端实现差异报告

## 1. 对比范围

本报告基于代码检查，记录以下两组目录的实现差异：

1. `store_application` vs `store-app-frontend-ts`
2. `store-app-frontend`（JavaScript）vs `store-app-frontend-ts`（TypeScript）

说明：你的原始请求是比较 `store_application` 和 `store-app-frontend-ts` 两个前端项目。但在当前仓库中，`store_application` 实际是 Spring Boot 后端服务，并不是前端项目。

---

## 2. 总结结论

1. `store_application` 与 `store-app-frontend-ts` **不是同类前端项目**，无法作为两个前端实现进行等价比较。
2. 即使忽略 JS/TS 语法差异，`store-app-frontend` 与 `store-app-frontend-ts` 在“最终功能行为与页面流程”上也**并非完全一致**。

---

## 3. 发现项：`store_application` vs `store-app-frontend-ts`

### 3.1 项目类型差异（后端 vs 前端）

`store_application` 中是 Spring 控制器与 API 路由，例如：

1. `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/ProductController.java:15`（`@RestController`）
2. `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/UserController.java:14`（`@RestController`）
3. `store_application/src/main/java/com/comp5348/practice9/group5/store/controller/ProductController.java:17`（`@RequestMapping("/store/users/{userId}/products")`）

在 `store_application` 下未发现前端页面资源（`.js/.jsx/.ts/.tsx/.html/.css`）。

### 3.2 结果

`store_application` 与 `store-app-frontend-ts` 处于不同应用层（后端/前端），因此不能作为“两个前端实现”比较是否一致。

---

## 4. 发现项：`store-app-frontend` vs `store-app-frontend-ts`

### 4.1 路由结构差异

TS 前端新增了 JS 版没有的产品路由：

1. `store-app-frontend-ts/src/App.tsx:46`（`/product`）
2. `store-app-frontend-ts/src/App.tsx:47`（`/product/:id`）

JS 前端对应位置没有这两个路由：

1. `store-app-frontend/src/App.js:20`
2. `store-app-frontend/src/App.js:26`

### 4.2 购买流程差异（核心功能行为）

JS 前端：

1. 在商品列表页直接加减数量并点击 `Buy Now`：
   `store-app-frontend/src/pages/product/product.js:16`
2. 点击后直接跳转到下单页：
   `store-app-frontend/src/pages/product/product.js:25`

TS 前端：

1. 商品列表先进入详情页：
   `store-app-frontend-ts/src/pages/product/ProductList.tsx:62`
2. 在详情页进行数量调整和下单：
   `store-app-frontend-ts/src/pages/product/ProductDetail.tsx:56`

### 4.3 个人资料更新行为差异

JS 前端：

1. 更新资料时用户 ID 写死为 `1`：
   `store-app-frontend/src/pages/user/profile.js:31`

TS 前端：

1. 使用当前会话中的登录用户 ID：
   `store-app-frontend-ts/src/pages/user/Profile.tsx:70`
2. 更新前要求密码不能为空：
   `store-app-frontend-ts/src/pages/user/Profile.tsx:75`

### 4.4 未登录与缺失状态的防护差异

JS 前端：

1. 多处直接读取 `sessionData.userId`：
   `store-app-frontend/src/pages/order/order_list.js:14`
2. 支付页也是直接读取：
   `store-app-frontend/src/pages/payment/payment_info.js:16`

TS 前端：

1. 订单列表页增加登录判断与错误提示：
   `store-app-frontend-ts/src/pages/order/OrderList.tsx:80`
2. 订单信息页增加状态判空与登录防护：
   `store-app-frontend-ts/src/pages/order/OrderInfo.tsx:35`
3. 支付页增加登录与订单数据防护：
   `store-app-frontend-ts/src/pages/payment/PaymentInfo.tsx:69`

### 4.5 支付成功后的行为差异

JS 前端：

1. 支付成功仅弹窗提示：
   `store-app-frontend/src/pages/payment/payment_info.js:30`

TS 前端：

1. 支付成功弹窗后跳转订单列表：
   `store-app-frontend-ts/src/pages/payment/PaymentInfo.tsx:88`
2. 跳转逻辑：
   `store-app-frontend-ts/src/pages/payment/PaymentInfo.tsx:90`

### 4.6 订单列表交互差异

JS 前端：

1. 取消支付成功后仅弹窗，不更新当前页面数据：
   `store-app-frontend/src/pages/order/order_list.js:21`

TS 前端：

1. 取消支付成功后会更新本地订单与支付状态：
   `store-app-frontend-ts/src/pages/order/OrderList.tsx:55`
2. 增加“无订单”空状态展示：
   `store-app-frontend-ts/src/pages/order/OrderList.tsx:115`

### 4.7 导航栏行为差异

退出登录行为：

1. JS 版使用整页刷新：
   `store-app-frontend/src/components/navbar/navbar.js:16`
2. TS 版改为路由跳转到登录页：
   `store-app-frontend-ts/src/components/navbar/Navbar.tsx:37`

移动端菜单链接：

1. JS 版是占位链接（`href="#"`）：
   `store-app-frontend/src/components/navbar/navbar.js:58`
2. TS 版改为具体路由链接（`/about`、`/services`、`/contact`）：
   `store-app-frontend-ts/src/components/navbar/Navbar.tsx:111`
3. `/services` 链接：
   `store-app-frontend-ts/src/components/navbar/Navbar.tsx:114`
4. `/contact` 链接：
   `store-app-frontend-ts/src/components/navbar/Navbar.tsx:117`

---

## 5. 最终评估

仅忽略 JS/TS 语法差异，无法得出“两端实现效果一致”的结论。

当前代码显示两者在以下方面存在实际差异：

1. 路由结构
2. 购买交互流程
3. 未登录防护与健壮性
4. 个人资料更新语义
5. 支付后跳转与订单列表联动行为

因此，两个前端在业务域上相近，但最终实现效果**并不完全一致**。
