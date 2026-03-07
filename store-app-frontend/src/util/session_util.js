const SESSION_KEYS = {
  SESSION: 'authSession',
  USER_ID: 'userId',
};

const parseStoredValue = (value) => {
  try {
    return JSON.parse(value);
  } catch {
    return null;
  }
};

const normalizeSession = (value) => {
  if (!value || typeof value !== 'object') {
    return null;
  }

  const userId = value.userId ?? value.user?.id;
  if (typeof userId !== 'number') {
    return null;
  }

  return {
    userId,
    accessToken: typeof value.accessToken === 'string' ? value.accessToken : '',
    user: value.user ?? { id: userId },
  };
};

export const setAuthSession = (value) => {
  const normalized = normalizeSession(value);

  if (!normalized) {
    return;
  }

  sessionStorage.setItem(SESSION_KEYS.SESSION, JSON.stringify(normalized));
  sessionStorage.setItem(SESSION_KEYS.USER_ID, normalized.userId.toString());
};

export const getAuthSession = () => {
  const rawSession = sessionStorage.getItem(SESSION_KEYS.SESSION);
  if (rawSession) {
    const normalized = normalizeSession(parseStoredValue(rawSession));
    if (normalized) {
      return normalized;
    }
    sessionStorage.removeItem(SESSION_KEYS.SESSION);
  }

  const legacyUserId = sessionStorage.getItem(SESSION_KEYS.USER_ID);
  if (!legacyUserId) {
    return null;
  }

  const parsedUserId = Number.parseInt(legacyUserId, 10);
  if (!Number.isFinite(parsedUserId)) {
    return null;
  }

  return {
    userId: parsedUserId,
    accessToken: '',
    user: { id: parsedUserId },
  };
};

export const getAccessToken = () => getAuthSession()?.accessToken ?? null;

export const setSessionData = (key, value) => {
  if (key === SESSION_KEYS.USER_ID || key === SESSION_KEYS.SESSION) {
    setAuthSession(value);
    return;
  }

  sessionStorage.setItem(key, JSON.stringify(value));
};

export const getSessionData = (key) => {
  if (key === SESSION_KEYS.USER_ID || key === SESSION_KEYS.SESSION) {
    return getAuthSession();
  }

  const data = sessionStorage.getItem(key);
  return data ? parseStoredValue(data) : null;
};

export const clearSessionData = (key) => {
  if (key === SESSION_KEYS.USER_ID || key === SESSION_KEYS.SESSION) {
    sessionStorage.removeItem(SESSION_KEYS.SESSION);
    sessionStorage.removeItem(SESSION_KEYS.USER_ID);
    return;
  }

  sessionStorage.removeItem(key);
};

export const clearAllSessionData = () => {
  sessionStorage.clear();
};
