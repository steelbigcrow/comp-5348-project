import http from '../http-common';
import PaymentService from './payment.service';

describe('payment.service', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('uses current-user payment endpoints', async () => {
    await PaymentService.createPayment(8, 15, { fromAccountId: 'ACC-1', address: 'Sydney' });
    await PaymentService.cancelPayment(8, 99, 15);

    expect(http.post).toHaveBeenCalledWith('/store/me/orders/15/payments', {
      fromAccountId: 'ACC-1',
      address: 'Sydney',
    });
    expect(http.put).toHaveBeenCalledWith('/store/me/orders/15/payments/99');
  });
});
