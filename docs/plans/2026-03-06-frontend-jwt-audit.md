# Frontend JWT Audit and Test Repair Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Verify whether the current JS storefront frontend and the TypeScript frontend are fully adapted to JWT-based authentication, then fix any test or implementation gaps proven by automated tests.

**Architecture:** Audit the two frontends separately because they are at different migration stages. Use tests as the source of truth: first confirm current JWT/session behavior, then run focused suites, add failing tests for uncovered JWT regressions, and make the smallest code changes required to align behavior with the backend auth contract.

**Tech Stack:** React 18, React Router 6, Axios, Jest, React Testing Library, MSW, TypeScript.

---

### Task 1: Audit JS frontend auth flow

**Files:**
- Review: `store-app-frontend/src/http-common.js`
- Review: `store-app-frontend/src/services/user.service.js`
- Review: `store-app-frontend/src/pages/auth/Login/Login.js`
- Review: `store-app-frontend/src/pages/auth/Register/Register.js`
- Review: `store-app-frontend/src/util/session_util.js`
- Review: `store-app-frontend/src/http-common.test.js`

**Steps:**
1. Trace login/register request endpoints and response handling.
2. Check whether session storage contains JWT payload or only legacy `userId` data.
3. Check whether Axios attaches `Authorization: Bearer ...` to protected requests.
4. Record concrete JWT adaptation gaps with file references.

**Test/Verification:**
- No command; static audit only.

### Task 2: Audit TS frontend auth flow

**Files:**
- Review: `store-app-frontend-ts/src/http-common.ts`
- Review: `store-app-frontend-ts/src/services/sessionUtil.ts`
- Review: `store-app-frontend-ts/src/services/userService.ts`
- Review: `store-app-frontend-ts/src/services/authService.ts`
- Review: `store-app-frontend-ts/src/pages/auth/Login/Login.tsx`
- Review: `store-app-frontend-ts/src/pages/auth/Register/Register.tsx`
- Review: `store-app-frontend-ts/src/http-common.integration.test.ts`
- Review: `store-app-frontend-ts/src/services/sessionUtil.test.ts`

**Steps:**
1. Trace login/register to confirm JWT session persistence.
2. Verify request interceptor adds bearer token.
3. Verify 401 refresh flow and logout session clearing.
4. Note any missing coverage or inconsistent legacy compatibility behavior.

**Test/Verification:**
- No command; static audit only.

### Task 3: Run current frontend test suites

**Files:**
- Run in: `store-app-frontend`
- Run in: `store-app-frontend-ts`

**Steps:**
1. Run JS frontend tests.
2. Run TS frontend tests.
3. Capture exact failures and group them by auth/JWT relevance.

**Test/Verification:**
- `npm test -- --watch=false`

### Task 4: Add missing failing JWT tests

**Files:**
- Update: auth-related test files under `store-app-frontend/src/**`
- Update: auth-related test files under `store-app-frontend-ts/src/**`
- Create only if needed: new focused auth/session tests next to covered modules

**Steps:**
1. For each proven auth gap, write the smallest failing automated test.
2. Prefer service/integration tests over broad UI snapshots.
3. Confirm each new test fails for the intended reason before implementation.

**Test/Verification:**
- Run only the new focused test files first.

### Task 5: Fix root causes

**Files:**
- Update only the minimal auth/session/request files implicated by failing tests

**Steps:**
1. Implement the smallest change that satisfies each failing JWT test.
2. Preserve existing API shapes where compatibility is intentional.
3. Avoid unrelated refactors.

**Test/Verification:**
- Re-run the focused failing tests after each fix.

### Task 6: Re-run verification and summarize readiness

**Files:**
- Review changed files and test outputs

**Steps:**
1. Re-run relevant JS frontend tests.
2. Re-run relevant TS frontend tests.
3. Summarize whether each frontend is fully JWT-adapted, partially adapted, or not adapted.
4. Call out any remaining risks that are not fixed in this pass.

**Test/Verification:**
- `npm test -- --watch=false`
