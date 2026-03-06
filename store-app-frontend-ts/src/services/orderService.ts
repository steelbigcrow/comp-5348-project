/**
 * 订单服务
 */

import http from '../http-common';
import type {
  CreateOrderRequest,
  IOrderService,
  Order,
  OrderListResponse,
  OrderResponse,
  UpdateOrderRequest,
} from '../types';

export const getOrderList = async (_userId?: number): Promise<OrderListResponse> => {
  return http.get<Order[]>('/store/me/orders');
};

export const getOrderListByUser = async (_userId?: number): Promise<OrderListResponse> => {
  return http.get<Order[]>('/store/me/orders');
};

export const getOrder = async (
  userIdOrOrderId: number,
  maybeOrderId?: number,
): Promise<OrderResponse> => {
  const orderId = maybeOrderId ?? userIdOrOrderId;
  return http.get<Order>(`/store/me/orders/${orderId}`);
};

export const createOrder = async (
  userIdOrData: number | CreateOrderRequest,
  maybeData?: CreateOrderRequest,
): Promise<OrderResponse> => {
  const data = typeof userIdOrData === 'number' ? maybeData : userIdOrData;
  return http.post<Order>('/store/me/orders', data);
};

export const updateOrder = async (
  userIdOrOrderId: number,
  orderIdOrData: number | UpdateOrderRequest,
  maybeData?: UpdateOrderRequest,
): Promise<OrderResponse> => {
  const orderId = typeof orderIdOrData === 'number' ? orderIdOrData : userIdOrOrderId;
  const data = typeof orderIdOrData === 'number' ? maybeData : orderIdOrData;
  return http.put<Order>(`/store/me/orders/${orderId}`, data);
};

const orderService: IOrderService = {
  getOrderList,
  getOrderListByUser,
  getOrder,
  create: createOrder,
  update: updateOrder,
};

export default orderService;
