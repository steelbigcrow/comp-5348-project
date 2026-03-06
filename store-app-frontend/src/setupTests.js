import '@testing-library/jest-dom';

jest.mock('axios', () => {
  const create = jest.fn((config = {}) => ({
    defaults: {
      baseURL: config.baseURL,
      headers: config.headers || {},
    },
    get: jest.fn(() => Promise.resolve({ data: [] })),
    post: jest.fn(() => Promise.resolve({ data: {} })),
    put: jest.fn(() => Promise.resolve({ data: {} })),
    delete: jest.fn(() => Promise.resolve({ data: {} })),
  }));

  return {
    __esModule: true,
    default: {
      create,
    },
  };
});
