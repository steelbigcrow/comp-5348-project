import authService, { login, logout, refresh, register } from './authService';

describe('authService', () => {
  it('exports login/register/refresh/logout functions', () => {
    expect(typeof login).toBe('function');
    expect(typeof register).toBe('function');
    expect(typeof refresh).toBe('function');
    expect(typeof logout).toBe('function');
    expect(typeof authService.login).toBe('function');
  });
});
