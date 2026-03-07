import http from '../http-common';

class PaymentService {

  createPayment(_userId, orderId, data) {
    return http.post(`/store/me/orders/${orderId}/payments`, data);
  }

  cancelPayment(_userId, paymentId, orderId) {
    return http.put(`/store/me/orders/${orderId}/payments/${paymentId}`);
  }


}

export default new PaymentService();
