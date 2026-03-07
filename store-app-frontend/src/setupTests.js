import '@testing-library/jest-dom';

jest.mock('axios', () => {
  const create = jest.fn((config = {}) => {
    const instance = {
      defaults: {
        baseURL: config.baseURL,
        headers: config.headers || {},
        withCredentials: config.withCredentials ?? false,
      },
      interceptors: {
        request: {
          handlers: [],
          use: jest.fn((fulfilled, rejected) => {
            instance.interceptors.request.handlers.push({ fulfilled, rejected });
            return instance.interceptors.request.handlers.length - 1;
          }),
        },
        response: {
          handlers: [],
          use: jest.fn((fulfilled, rejected) => {
            instance.interceptors.response.handlers.push({ fulfilled, rejected });
            return instance.interceptors.response.handlers.length - 1;
          }),
        },
      },
    };

    const applyRequestInterceptors = async (requestConfig = {}) => {
      let nextConfig = {
        ...requestConfig,
        headers: { ...(requestConfig.headers || {}) },
      };

      for (const handler of instance.interceptors.request.handlers) {
        if (handler.fulfilled) {
          nextConfig = await handler.fulfilled(nextConfig);
        }
      }

      return nextConfig;
    };

    instance.request = jest.fn(async (requestConfig = {}) => ({
      status: 200,
      data: {},
      config: await applyRequestInterceptors(requestConfig),
    }));

    instance.get = jest.fn(async (url, requestConfig = {}) =>
      instance.request({ ...requestConfig, method: 'get', url }),
    );

    instance.post = jest.fn(async (url, data = {}, requestConfig = {}) =>
      instance.request({ ...requestConfig, method: 'post', url, data }),
    );

    instance.put = jest.fn(async (url, data = {}, requestConfig = {}) =>
      instance.request({ ...requestConfig, method: 'put', url, data }),
    );

    instance.delete = jest.fn(async (url, requestConfig = {}) =>
      instance.request({ ...requestConfig, method: 'delete', url }),
    );

    return instance;
  });

  return {
    __esModule: true,
    default: {
      create,
    },
    create,
  };
});
