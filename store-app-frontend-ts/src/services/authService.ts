import axios from 'axios';
import type { AuthPayload, LoginRequest, RegisterRequest } from '../types';

const baseURL = process.env.REACT_APP_API_BASE_URL || 'https://localhost:8080';

const authClient = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    'Content-type': 'application/json',
  },
});

export const refresh = async () => authClient.post<AuthPayload>('/store/auth/refresh', {});
export const logout = async () => authClient.post('/store/auth/logout', {});
export const login = async (data: LoginRequest) => authClient.post<AuthPayload>('/store/auth/login', data);
export const register = async (data: RegisterRequest) => authClient.post<AuthPayload>('/store/auth/register', data);

const authService = {
  login,
  logout,
  refresh,
  register,
};

export default authService;
