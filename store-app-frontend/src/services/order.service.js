import http from '../http-common';

class OrderService {
  update(orderId, data) {
    return http.put(`/store/me/orders/${orderId}`, data);
  }

  getOrderList() {
    return http.get('/store/me/orders');
  }

  getOrderListByUser(_id) {
    return http.get('/store/me/orders');
  }

  getOrder(orderId) {
    return http.get(`/store/me/orders/${orderId}`);
  }

  create(_id, data) {
    return http.post('/store/me/orders', data);
  }


}

export default new OrderService();
