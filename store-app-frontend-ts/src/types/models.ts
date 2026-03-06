/**
 * 数据模型类型定义
 * 定义应用中使用的核心数据结构
 */

export interface User {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  password?: string;
}

export interface AuthPayload {
  accessToken: string;
  user: User;
}

export interface LoginFormData {
  email: string;
  password: string;
}

export interface RegisterFormData {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
}

export interface UserProfileFormData {
  firstName: string;
  lastName: string;
  email?: string;
  password: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
}

export interface ProductWithQuantity extends Product {
  quantity: number;
}

export type OrderStatus = 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'REFUNDED' | 'CANCELLED';
export type DeliveryStatus = 'EMPTY' | 'PENDING' | 'SETUP' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

export interface Order {
  id: number;
  timestamp: string;
  quantity: number;
  amount: number;
  orderStatus: OrderStatus;
  deliveryStatus: DeliveryStatus;
  product: Product;
  user: User;
  payment?: Payment;
}

export interface OrderItem {
  productId: number;
  quantity: number;
}

export interface CreateOrderData {
  productId: number;
  quantity: number;
}

export interface OrderInfoLocationState {
  productId: number;
  name: string;
  price: number;
  quantity: number;
  description: string;
}

export type PaymentStatus = 'PENDING' | 'PAID' | 'COMPLETED' | 'REFUNDED' | 'CANCELLED';

export interface Payment {
  id: number;
  amount: number;
  paymentStatus: PaymentStatus;
  transactionRecordId: string;
  fromAccountId?: string;
}

export interface CreatePaymentData {
  fromAccountId: string;
  quantity: number;
  address: string;
}

export interface PaymentInfoLocationState {
  productId: number;
  data: Order;
  name: string;
  price: number;
  quantity: number;
  total: string;
}

export interface SessionData {
  userId: number;
  accessToken: string;
  user: User;
}

export type SessionKey = 'authSession' | 'userId';
