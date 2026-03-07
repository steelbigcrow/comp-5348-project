import http from '../http-common';
import UserDataService from './user.service';

describe('user.service', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('posts login credentials to the JWT auth endpoint', async () => {
    const payload = { email: 'user@example.com', password: 'secret' };

    await UserDataService.login(payload);

    expect(http.post).toHaveBeenCalledWith('/store/auth/login', payload);
  });

  it('posts register data to the JWT auth endpoint', async () => {
    const payload = {
      firstName: 'Ada',
      lastName: 'Lovelace',
      email: 'ada@example.com',
      password: 'secret',
    };

    await UserDataService.create(payload);

    expect(http.post).toHaveBeenCalledWith('/store/auth/register', payload);
  });

  it('uses current-user endpoints for profile reads and updates', async () => {
    await UserDataService.get(5);
    await UserDataService.update(5, { firstName: 'Grace' });

    expect(http.get).toHaveBeenCalledWith('/store/me/info');
    expect(http.put).toHaveBeenCalledWith('/store/me/info', { firstName: 'Grace' });
  });

  it('calls logout on the auth endpoint', async () => {
    await UserDataService.logout();

    expect(http.post).toHaveBeenCalledWith('/store/auth/logout', {});
  });
});
