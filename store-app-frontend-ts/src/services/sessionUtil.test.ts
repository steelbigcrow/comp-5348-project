import { authFixture } from '../test/fixtures';
import {
  clearSession,
  getAccessToken,
  getSession,
  getUserId,
  isLoggedIn,
  setSession,
  setUserId,
  updateAccessToken,
} from './sessionUtil';

describe('sessionUtil', () => {
  beforeEach(() => {
    sessionStorage.clear();
  });

  it('returns null when no auth session is stored', () => {
    expect(getAccessToken()).toBeNull();
    expect(getSession()).toBeNull();
    expect(isLoggedIn()).toBe(false);
  });

  it('stores and reads auth session from sessionStorage', () => {
    setSession(authFixture);
    expect(getAccessToken()).toBe('access-token');
    expect(getUserId()).toBe(1);
    expect(getSession()).toEqual({ ...authFixture, userId: 1 });
  });

  it('updates the access token without dropping the user', () => {
    setSession(authFixture);
    updateAccessToken('access-token-2');
    expect(getAccessToken()).toBe('access-token-2');
    expect(getSession()?.user.email).toBe(authFixture.user.email);
  });

  it('keeps legacy userId helper without treating it as a login session', () => {
    setUserId(123);

    expect(getUserId()).toBe(123);
    expect(getSession()).toBeNull();
    expect(isLoggedIn()).toBe(false);
  });

  it('clearSession removes all stored auth state', () => {
    setSession(authFixture);
    clearSession();
    expect(sessionStorage.getItem('authSession')).toBeNull();
    expect(sessionStorage.getItem('userId')).toBeNull();
    expect(getSession()).toBeNull();
  });
});
