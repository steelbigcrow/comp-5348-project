# JWT Authentication Design

**Date:** 2026-03-06
**Branch:** `feature/JWT`

## Goal

Introduce JWT-based authentication for the store system using short-lived access tokens and refresh tokens, and migrate the TypeScript frontend to authenticated `/store/me/**` APIs instead of user-id based routes.

## Approved Scope

- Use **Spring Security + JWT** in `store_application`
- Migrate authenticated user APIs to **`/store/me/**`** routes
- Only update **`store-app-frontend-ts`**
- Support **access token + refresh token**
- Store **refresh token in `HttpOnly + Secure` cookie**
- Support **single device / single session** only
- Keep product browsing APIs public

## Architecture

### Backend

`store_application` becomes the authentication gateway for the web storefront. It issues JWTs, refreshes access tokens, invalidates sessions on logout, and protects user-owned resources through Spring Security.

The backend exposes two API groups:

- Public auth routes under `/store/auth/**`
- Protected current-user routes under `/store/me/**`

All protected routes resolve the user from the authenticated JWT instead of trusting a client-provided user id.

### Frontend

`store-app-frontend-ts` stores the access token and current user in `sessionStorage`. The refresh token is never accessible to frontend JavaScript; the browser sends it automatically through a secure cookie during refresh requests.

The HTTP client attaches `Authorization: Bearer <accessToken>` to protected requests. When an access token expires, the frontend attempts one refresh, updates the local access token, and retries the original request once.

## Token Model

### Access Token

- Returned in response body
- Stored in frontend `sessionStorage`
- Used in `Authorization` header
- Short-lived
- Claims:
  - `sub`: user id
  - `email`
  - `type`: `access`
  - `iat`
  - `exp`

### Refresh Token

- Sent as `HttpOnly + Secure` cookie
- Not readable by frontend JavaScript
- Longer-lived than access token
- Rotated on every successful refresh
- Claims:
  - `sub`: user id
  - `type`: `refresh`
  - `jti`
  - `iat`
  - `exp`

## Session Model

The system supports one active refresh token per user.

- A new login invalidates the previous refresh token
- Refresh rotates both the cookie token and the stored server-side token hash
- Logout clears the cookie and invalidates the stored refresh token

## Data Model Changes

Extend `User` in `store_application` with refresh-token state:

- `refreshTokenHash`
- `refreshTokenExpiry`

Only the hash is persisted. Raw refresh tokens are never stored in the database.

## API Design

### Public Auth APIs

- `POST /store/auth/register`
- `POST /store/auth/login`
- `POST /store/auth/refresh`
- `POST /store/auth/logout`

### Protected Current-User APIs

- `GET /store/me/info`
- `PUT /store/me/info`
- `GET /store/me/orders`
- `GET /store/me/orders/{orderId}`
- `POST /store/me/orders`
- `POST /store/me/orders/{orderId}/payments`
- `GET /store/me/orders/{orderId}/payments/{paymentId}`
- `PUT /store/me/orders/{orderId}/payments/{paymentId}`

### Product APIs

Product listing and detail routes stay public for now.

## Response Shapes

### Register / Login Success

```json
{
  "accessToken": "<jwt>",
  "user": {
    "id": 1,
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com"
  }
}
```

### Refresh Success

```json
{
  "accessToken": "<new-jwt>",
  "user": {
    "id": 1,
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com"
  }
}
```

Refresh also rotates the refresh-token cookie.

## Security Rules

- Anonymous access allowed only for auth endpoints and public product endpoints
- Any `/store/me/**` endpoint requires a valid access token
- Order and payment lookups must be filtered by the authenticated user id
- Missing/expired/invalid access token returns `401`
- Missing/expired/invalid refresh token returns `401`
- Authenticated access to another user's resources returns `403`

## Frontend Changes

### Session Storage

Replace the current session shape that stores only `userId` with:

- `accessToken`
- `user`

### HTTP Client

- Add bearer-token injection for protected requests
- Add refresh workflow for `401` responses
- Prevent parallel refresh storms using a shared in-flight refresh promise
- Avoid retry loops for `/store/auth/refresh`

### Page and Service Migration

Update the TypeScript frontend to consume `/store/auth/**` and `/store/me/**` routes.

This includes:

- auth pages
- session helpers
- user service
- order service
- payment service
- navbar login state
- pages that previously depended on `sessionStorage.userId`

## Error Handling

### Backend

- `400 Bad Request`: validation failures
- `401 Unauthorized`: invalid credentials, invalid/expired tokens, missing auth
- `403 Forbidden`: authenticated but not allowed to access the resource
- `404 Not Found`: current user resource does not exist

### Frontend

- On `401` from a protected request, try refresh once
- If refresh succeeds, retry the original request once
- If refresh fails, clear local session and return to login flow
- Show backend error messages when available

## Testing Strategy

### Backend

Add or update tests for:

- JWT generation and validation
- Register/login responses returning access tokens
- Refresh rotation and logout invalidation
- Security protection for `/store/me/**`
- Order/payment ownership checks

### Frontend

Add or update tests for:

- Saving `accessToken + user` on login/register
- Injecting `Authorization` header
- Refresh-on-401 behavior
- Clearing session on refresh failure
- `/store/me/**` API usage without `userId` route construction

## Delivery Notes

This design intentionally prioritizes correctness and security over preserving old route shapes. The migration keeps product browsing public while moving user-owned operations to JWT-backed current-user APIs.
