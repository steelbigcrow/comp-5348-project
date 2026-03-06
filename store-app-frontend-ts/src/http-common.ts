/**
 * Axios HTTP客户端配置
 */

import axios from 'axios';
import type { AxiosError, AxiosInstance, InternalAxiosRequestConfig } from 'axios';
import type { AuthPayload } from './types';
import { clearSession, getSession, setSession } from './services/sessionUtil';

const baseURL = process.env.REACT_APP_API_BASE_URL || 'https://localhost:8080';

const http: AxiosInstance = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-type': 'application/json',
  },
});

const refreshClient: AxiosInstance = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-type': 'application/json',
  },
});

let refreshPromise: Promise<string> | null = null;

const refreshAccessToken = async (): Promise<string> => {
  const response = await refreshClient.post<AuthPayload>('/store/auth/refresh', {});

  setSession({
    userId: response.data.userId ?? response.data.user.id,
    accessToken: response.data.accessToken,
    user: response.data.user,
  });

  return response.data.accessToken;
};

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const session = getSession();
  if (session?.accessToken) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${session.accessToken}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined;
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
      clearSession();
      throw refreshError;
    }
  },
);

export default http;
