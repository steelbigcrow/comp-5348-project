export {};

import { rest } from 'msw';
import { authFixture, refreshedAuthFixture, userFixture } from './test/fixtures';
import { server } from './test/msw/server';
import { getSession, setSession } from './services/sessionUtil';

const DEFAULT_BASE_URL = 'https://localhost:8080';

describe('http-common integration', () => {
  const originalEnvBaseUrl = process.env.REACT_APP_API_BASE_URL;

  afterEach(() => {
    if (originalEnvBaseUrl === undefined) {
      delete process.env.REACT_APP_API_BASE_URL;
    } else {
      process.env.REACT_APP_API_BASE_URL = originalEnvBaseUrl;
    }
    jest.resetModules();
  });

  it('builds HTTPS URI for representative product API', async () => {
    delete process.env.REACT_APP_API_BASE_URL;
    jest.resetModules();

    const module = await import('./http-common');
    const http = module.default;

    const fullUri = http.getUri({ url: '/store/users/1/products' });
    expect(fullUri).toBe(`${DEFAULT_BASE_URL}/store/users/1/products`);
  });

  it('adds Authorization header for protected requests', async () => {
    setSession(authFixture);
    let receivedAuthorization = '';

    server.use(
      rest.get('*/store/me/info', (req, res, ctx) => {
        receivedAuthorization = req.headers.get('authorization') ?? '';
        return res(ctx.status(200), ctx.json(userFixture));
      }),
    );

    const module = await import('./http-common');
    const http = module.default;
    const response = await http.get('/store/me/info');

    expect(response.status).toBe(200);
    expect(receivedAuthorization).toBe('Bearer access-token');
  });

  it('refreshes once on 401 and retries the original request', async () => {
    setSession({ ...authFixture, accessToken: 'expired-token' });
    let requestCount = 0;

    server.use(
      rest.get('*/store/me/info', (req, res, ctx) => {
        requestCount += 1;
        const authorization = req.headers.get('authorization');
        if (authorization === `Bearer ${refreshedAuthFixture.accessToken}`) {
          return res(ctx.status(200), ctx.json(userFixture));
        }
        return res(ctx.status(401), ctx.json({ message: 'Expired token' }));
      }),
      rest.post('*/store/auth/refresh', (_req, res, ctx) => {
        return res(ctx.status(200), ctx.json(refreshedAuthFixture));
      }),
    );

    const module = await import('./http-common');
    const http = module.default;
    const response = await http.get('/store/me/info');

    expect(response.status).toBe(200);
    expect(requestCount).toBe(2);
    expect(getSession()?.accessToken).toBe(refreshedAuthFixture.accessToken);
  });
});
