/**
 * 用户服务
 * 处理用户相关的 API 请求
 */

import http from '../http-common';
import type {
  AuthResponse,
  IUserService,
  LoginRequest,
  RegisterRequest,
  UpdateUserRequest,
  User,
  UserResponse,
} from '../types';

export const login = async (data: LoginRequest): Promise<AuthResponse> => {
  return http.post('/store/auth/login', data);
};

export const register = async (data: RegisterRequest): Promise<AuthResponse> => {
  return http.post('/store/auth/register', data);
};

export const getUser = async (_id?: number): Promise<UserResponse> => {
  return http.get<User>('/store/me/info');
};

export const updateUser = async (
  idOrData: number | UpdateUserRequest,
  maybeData?: UpdateUserRequest,
): Promise<UserResponse> => {
  const data = typeof idOrData === 'number' ? maybeData : idOrData;
  return http.put<User>('/store/me/info', data);
};

export const logout = async (): Promise<void> => {
  await http.post('/store/auth/logout');
};

const userService: IUserService = {
  login,
  create: register,
  get: getUser,
  update: updateUser,
};

export default userService;
