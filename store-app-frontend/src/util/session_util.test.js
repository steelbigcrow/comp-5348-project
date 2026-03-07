import {
  clearSessionData,
  getAccessToken,
  getSessionData,
  setSessionData,
} from './session_util';

describe('session_util', () => {
  beforeEach(() => {
    sessionStorage.clear();
  });

  it('stores and reads JWT session data via compatibility helpers', () => {
    setSessionData('userId', {
      userId: 7,
      accessToken: 'access-token',
      user: {
        id: 7,
        firstName: 'Ada',
      },
    });

    expect(getSessionData('userId')).toEqual({
      userId: 7,
      accessToken: 'access-token',
      user: {
        id: 7,
        firstName: 'Ada',
      },
    });
    expect(getAccessToken()).toBe('access-token');
    expect(sessionStorage.getItem('authSession')).toContain('access-token');
    expect(sessionStorage.getItem('userId')).toBe('7');
  });

  it('falls back to legacy userId storage when authSession is missing', () => {
    sessionStorage.setItem('userId', '9');

    expect(getSessionData('userId')).toEqual({
      userId: 9,
      accessToken: '',
      user: {
        id: 9,
      },
    });
  });

  it('clears both authSession and userId compatibility keys', () => {
    setSessionData('userId', {
      userId: 3,
      accessToken: 'to-clear',
      user: {
        id: 3,
      },
    });

    clearSessionData('userId');

    expect(sessionStorage.getItem('authSession')).toBeNull();
    expect(sessionStorage.getItem('userId')).toBeNull();
    expect(getSessionData('userId')).toBeNull();
  });
});
