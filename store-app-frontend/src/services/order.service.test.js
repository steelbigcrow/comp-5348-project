import http from '../http-common';
import OrderService from './order.service';

describe('order.service', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('uses current-user order endpoints', async () => {
    await OrderService.getOrderListByUser(8);
    await OrderService.create(8, { productId: 1, quantity: 2 });

    expect(http.get).toHaveBeenCalledWith('/store/me/orders');
    expect(http.post).toHaveBeenCalledWith('/store/me/orders', { productId: 1, quantity: 2 });
  });
});
