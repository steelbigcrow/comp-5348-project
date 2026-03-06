export {};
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
});

