import '@testing-library/jest-dom';
import { TransformStream } from 'stream/web';
import { TextDecoder, TextEncoder } from 'util';

jest.mock('axios', () => {
  const create = jest.fn((config = {}) => {
    const baseURL = config.baseURL ?? '';
    const defaultHeaders = config.headers ?? {};

    const request = async (method, url, data) => {
      const response = await fetch(`${baseURL}${url}`, {
        method,
        headers: {
          'Content-Type': 'application/json',
          ...defaultHeaders,
        },
        body: data === undefined ? undefined : JSON.stringify(data),
      });

      const responseData = await response
        .clone()
        .json()
        .catch(async () => response.text());

      if (!response.ok) {
        const error = new Error(`Request failed with status ${response.status}`) as Error & {
          response?: { data: unknown; status: number };
          request?: Record<string, never>;
        };
        error.response = { data: responseData, status: response.status };
        error.request = {};
        throw error;
      }

      return {
        data: responseData,
        status: response.status,
        headers: {},
        config: { method, url, data },
      };
    };

    return {
      defaults: {
        baseURL,
        headers: defaultHeaders,
      },
      getUri: ({ url }: { url?: string }) => `${baseURL}${url ?? ''}`,
      get: (url: string) => request('GET', url),
      post: (url: string, data?: unknown) => request('POST', url, data),
      put: (url: string, data?: unknown) => request('PUT', url, data),
      delete: (url: string) => request('DELETE', url),
    };
  });

  return {
    __esModule: true,
    default: {
      create,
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
