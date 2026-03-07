import axios from 'axios';
import { clearSessionData, getAccessToken, setAuthSession } from './util/session_util';

const baseURL = process.env.REACT_APP_API_BASE_URL || 'https://localhost:8080';

const http = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-type': 'application/json',
  },
});

const refreshClient = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-type': 'application/json',
  },
});

let refreshPromise = null;

const refreshAccessToken = async () => {
  const response = await refreshClient.post('/store/auth/refresh', {});

  setAuthSession({
    userId: response.data.user?.id,
    accessToken: response.data.accessToken,
    user: response.data.user,
  });

  return response.data.accessToken;
};

http.interceptors.request.use((config) => {
  const accessToken = getAccessToken();
  if (accessToken) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    const requestUrl = originalRequest?.url ?? '';

    if (
      error.response?.status !== 401 ||
      !originalRequest ||
      originalRequest._retry ||
      requestUrl.includes('/store/auth/login') ||
      requestUrl.includes('/store/auth/register') ||
      requestUrl.includes('/store/auth/refresh') ||
      requestUrl.includes('/store/auth/logout')
    ) {
      throw error;
    }

    originalRequest._retry = true;

    try {
      if (!refreshPromise) {
        refreshPromise = refreshAccessToken().finally(() => {
          refreshPromise = null;
        });
      }

      const nextAccessToken = await refreshPromise;
      originalRequest.headers = originalRequest.headers ?? {};
      originalRequest.headers.Authorization = `Bearer ${nextAccessToken}`;
      return http.request(originalRequest);
    } catch (refreshError) {
      clearSessionData('userId');
      throw refreshError;
    }
  },
);

export default http;
