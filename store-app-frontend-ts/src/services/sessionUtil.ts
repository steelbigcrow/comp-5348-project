/**
 * 会话工具服务
 */

import type { AuthPayload, SessionData, User } from '../types';

const SESSION_KEYS = {
  SESSION: 'authSession',
  USER_ID: 'userId',
} as const;

const legacyUser = (userId: number): User => ({
  id: userId,
  firstName: '',
  lastName: '',
  email: '',
});

export const getLegacyUserId = (): number | null => {
  const legacyUserId = sessionStorage.getItem(SESSION_KEYS.USER_ID);
  if (!legacyUserId) {
    return null;
  }

  const parsedUserId = parseInt(legacyUserId, 10);
  return Number.isFinite(parsedUserId) ? parsedUserId : null;
};

export const getUserId = (): number | null => getSession()?.userId ?? getLegacyUserId();

export const setUserId = (userId: number): void => {
  sessionStorage.setItem(SESSION_KEYS.USER_ID, userId.toString());
};

export const getSession = (): SessionData | null => {
  const rawSession = sessionStorage.getItem(SESSION_KEYS.SESSION);
  if (rawSession) {
    try {
      const parsed = JSON.parse(rawSession) as Partial<SessionData>;
      const user = parsed.user;
      const userId = parsed.userId ?? user?.id;
      if (typeof userId === 'number' && user && typeof parsed.accessToken === 'string') {
        return {
          userId,
          accessToken: parsed.accessToken,
          user,
        };
      }
    } catch {
      sessionStorage.removeItem(SESSION_KEYS.SESSION);
    }
  }

  return null;
};

export const getAccessToken = (): string | null => {
  return getSession()?.accessToken ?? null;
};

export const setSession = (data: SessionData | AuthPayload): void => {
  const normalized: SessionData = {
    userId: 'userId' in data && typeof data.userId === 'number' ? data.userId : data.user.id,
    accessToken: data.accessToken,
    user: data.user,
  };

  sessionStorage.setItem(SESSION_KEYS.SESSION, JSON.stringify(normalized));
  sessionStorage.setItem(SESSION_KEYS.USER_ID, normalized.userId.toString());
};

export const updateAccessToken = (accessToken: string): void => {
  const session = getSession();
  if (!session) {
    return;
  }

  setSession({
    ...session,
    accessToken,
  });
};

export const clearSession = (): void => {
  sessionStorage.removeItem(SESSION_KEYS.SESSION);
  sessionStorage.removeItem(SESSION_KEYS.USER_ID);
};

export const isLoggedIn = (): boolean => getSession() !== null;

const sessionUtil = {
  getAccessToken,
  getLegacyUserId,
  getSession,
  getUserId,
  setSession,
  setUserId,
  updateAccessToken,
  clearSession,
  isLoggedIn,
};

export default sessionUtil;
