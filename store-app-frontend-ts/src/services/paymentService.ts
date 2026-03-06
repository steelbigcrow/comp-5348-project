/**
 * 支付服务
 */

import http from '../http-common';
import type { CreatePaymentRequest, IPaymentService, Payment, PaymentResponse } from '../types';

export const createPayment = async (
  userIdOrOrderId: number,
  orderIdOrData: number | CreatePaymentRequest,
  maybeData?: CreatePaymentRequest,
): Promise<PaymentResponse> => {
  const orderId = typeof orderIdOrData === 'number' ? orderIdOrData : userIdOrOrderId;
  const data = typeof orderIdOrData === 'number' ? maybeData : orderIdOrData;
  return http.post<Payment>(`/store/me/orders/${orderId}/payments`, data);
};

export const getPayment = async (
  userIdOrOrderId: number,
  orderIdOrPaymentId: number,
  maybePaymentId?: number,
): Promise<PaymentResponse> => {
  const orderId = maybePaymentId === undefined ? userIdOrOrderId : orderIdOrPaymentId;
  const paymentId = maybePaymentId ?? orderIdOrPaymentId;
  return http.get<Payment>(`/store/me/orders/${orderId}/payments/${paymentId}`);
};

export const cancelPayment = async (
  userIdOrPaymentId: number,
  paymentIdOrOrderId: number,
  maybeOrderId?: number,
): Promise<PaymentResponse> => {
  const paymentId = maybeOrderId === undefined ? userIdOrPaymentId : paymentIdOrOrderId;
  const orderId = maybeOrderId ?? paymentIdOrOrderId;
  return http.put<Payment>(`/store/me/orders/${orderId}/payments/${paymentId}`);
};

const paymentService: IPaymentService = {
  createPayment,
  cancelPayment,
  getPayment,
};

export default paymentService;
