/**
 * API 响应类型定义
 */

import type { AxiosResponse } from 'axios';
import type { Order, Payment, Product, SessionData, User } from './models';

export interface ApiResponse<T> {
  data: T;
  status: number;
  statusText: string;
}

export interface ApiErrorResponse {
  message: string;
  code?: string;
  details?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface UpdateUserRequest {
  firstName: string;
  lastName: string;
  password: string;
}

export interface AuthPayload extends SessionData {}

export type AuthResponse = AxiosResponse<AuthPayload>;
export type UserResponse = AxiosResponse<User>;
export type ProductListResponse = AxiosResponse<Product[]>;
export type ProductResponse = AxiosResponse<Product>;

export interface CreateProductRequest {
  name: string;
  description: string;
  price: number;
}

export interface UpdateProductRequest {
  name?: string;
  description?: string;
  price?: number;
}

export type OrderResponse = AxiosResponse<Order>;
export type OrderListResponse = AxiosResponse<Order[]>;

export interface CreateOrderRequest {
  productId: number;
  quantity: number;
}

export interface UpdateOrderRequest {
  orderStatus?: string;
  deliveryStatus?: string;
}

export type PaymentResponse = AxiosResponse<Payment>;

export interface CreatePaymentRequest {
  fromAccountId: string;
  quantity: number;
  address: string;
}

export interface CancelPaymentParams {
  userId: number;
  paymentId: number;
  orderId: number;
}

export interface IUserService {
  login(data: LoginRequest): Promise<AuthResponse>;
  create(data: RegisterRequest): Promise<AuthResponse>;
  get(id?: number): Promise<UserResponse>;
  update(idOrData: number | UpdateUserRequest, data?: UpdateUserRequest): Promise<UserResponse>;
}

export interface IProductService {
  getProductList(): Promise<ProductListResponse>;
  getAllProducts(): Promise<ProductListResponse>;
  getProduct(userId: number, id: number): Promise<ProductResponse>;
  create(userId: number, data: CreateProductRequest): Promise<ProductResponse>;
  update(userId: number, id: number, data: UpdateProductRequest): Promise<ProductResponse>;
  delete(userId: number, id: number): Promise<ProductResponse>;
}

export interface IOrderService {
  getOrderList(userId: number): Promise<OrderListResponse>;
  getOrderListByUser(userId: number): Promise<OrderListResponse>;
  getOrder(userId: number, orderId: number): Promise<OrderResponse>;
  create(userId: number, data: CreateOrderRequest): Promise<OrderResponse>;
  update(userId: number, orderId: number, data: UpdateOrderRequest): Promise<OrderResponse>;
}

export interface IPaymentService {
  createPayment(userId: number, orderId: number, data: CreatePaymentRequest): Promise<PaymentResponse>;
  cancelPayment(userId: number, paymentId: number, orderId: number): Promise<PaymentResponse>;
  getPayment(userId: number, orderId: number, paymentId: number): Promise<PaymentResponse>;
}
