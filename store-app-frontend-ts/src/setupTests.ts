import '@testing-library/jest-dom';
import { TransformStream } from 'stream/web';
import { TextDecoder, TextEncoder } from 'util';

jest.mock('axios', () => {
  const buildInstance = (config: Record<string, unknown> = {}) => {
    const baseURL = String(config.baseURL ?? '');
    const defaultHeaders = (config.headers as Record<string, string> | undefined) ?? {};
    const defaultWithCredentials = Boolean(config.withCredentials);
    const requestHandlers: Array<(value: Record<string, unknown>) => Promise<Record<string, unknown>> | Record<string, unknown>> = [];
    const responseHandlers: Array<(value: unknown) => Promise<unknown> | unknown> = [];
    const errorHandlers: Array<(error: unknown) => Promise<unknown> | unknown> = [];

    const applyRequestInterceptors = async (requestConfig: Record<string, unknown>) => {
      let current = requestConfig;
      for (const handler of requestHandlers) {
        current = (await handler(current)) as Record<string, unknown>;
      }
      return current;
    };

    const applyResponseInterceptors = async (response: unknown) => {
      let current = response;
      for (const handler of responseHandlers) {
        current = await handler(current);
      }
      return current;
    };

    const applyErrorInterceptors = async (error: unknown) => {
      let currentError = error;
      for (const handler of errorHandlers) {
        try {
          return await handler(currentError);
        } catch (nextError) {
          currentError = nextError;
        }
      }
      throw currentError;
    };

    const request = async (requestConfig: Record<string, unknown>) => {
      const mergedConfig = await applyRequestInterceptors({
        baseURL,
        headers: {
          ...defaultHeaders,
          ...((requestConfig.headers as Record<string, string> | undefined) ?? {}),
        },
        method: String(requestConfig.method ?? 'GET').toUpperCase(),
        url: String(requestConfig.url ?? ''),
        data: requestConfig.data,
        withCredentials: requestConfig.withCredentials ?? defaultWithCredentials,
      });

      try {
        const response = await fetch(`${baseURL}${String(mergedConfig.url ?? '')}`, {
          method: String(mergedConfig.method),
          headers: mergedConfig.headers as HeadersInit,
          body:
            mergedConfig.data === undefined ? undefined : JSON.stringify(mergedConfig.data as unknown),
          credentials: mergedConfig.withCredentials ? 'include' : 'same-origin',
        });

        const responseData = await response
          .clone()
          .json()
          .catch(async () => response.text());

        const axiosResponse = {
          data: responseData,
          status: response.status,
          headers: {},
          config: mergedConfig,
        };

        if (!response.ok) {
          const error = new Error(`Request failed with status ${response.status}`) as Error & {
            response?: typeof axiosResponse;
            request?: Record<string, never>;
            config?: Record<string, unknown>;
          };
          error.response = axiosResponse;
          error.request = {};
          error.config = mergedConfig;
          throw error;
        }

        return await applyResponseInterceptors(axiosResponse);
      } catch (error) {
        return await applyErrorInterceptors(error);
      }
    };

    return {
      defaults: {
        baseURL,
        headers: defaultHeaders,
        withCredentials: defaultWithCredentials,
      },
      interceptors: {
        request: {
          use: (fulfilled: (value: Record<string, unknown>) => Record<string, unknown>) => {
            requestHandlers.push(fulfilled);
            return requestHandlers.length - 1;
          },
          eject: () => undefined,
        },
        response: {
          use: (
            fulfilled?: (value: unknown) => unknown,
            rejected?: (error: unknown) => unknown,
          ) => {
            if (fulfilled) {
              responseHandlers.push(fulfilled);
            }
            if (rejected) {
              errorHandlers.push(rejected);
            }
            return Math.max(responseHandlers.length, errorHandlers.length) - 1;
          },
          eject: () => undefined,
        },
      },
      getUri: ({ url }: { url?: string }) => `${baseURL}${url ?? ''}`,
      request,
      get: (url: string, requestConfig: Record<string, unknown> = {}) =>
        request({ ...requestConfig, method: 'GET', url }),
      post: (url: string, data?: unknown, requestConfig: Record<string, unknown> = {}) =>
        request({ ...requestConfig, method: 'POST', url, data }),
      put: (url: string, data?: unknown, requestConfig: Record<string, unknown> = {}) =>
        request({ ...requestConfig, method: 'PUT', url, data }),
      delete: (url: string, requestConfig: Record<string, unknown> = {}) =>
        request({ ...requestConfig, method: 'DELETE', url }),
    };
  };

  const defaultInstance = buildInstance();

  return {
    __esModule: true,
    default: {
      create: jest.fn(buildInstance),
      post: defaultInstance.post,
      get: defaultInstance.get,
      put: defaultInstance.put,
      delete: defaultInstance.delete,
      request: defaultInstance.request,
    },
  };
});

if (typeof globalThis.TransformStream === 'undefined') {
  (globalThis as unknown as { TransformStream: typeof TransformStream }).TransformStream =
    TransformStream;
}

if (typeof globalThis.TextEncoder === 'undefined') {
  (globalThis as unknown as { TextEncoder: typeof TextEncoder }).TextEncoder = TextEncoder;
}

if (typeof globalThis.TextDecoder === 'undefined') {
  (globalThis as unknown as { TextDecoder: typeof TextDecoder }).TextDecoder = TextDecoder;
}

const { server } = require('./test/msw/server') as typeof import('./test/msw/server');

beforeAll(() => {
  server.listen({ onUnhandledRequest: 'error' });
});

afterEach(() => {
  server.resetHandlers();
  sessionStorage.clear();
});

afterAll(() => {
  server.close();
});
