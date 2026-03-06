import { rest } from 'msw';
import {
  cancelledPaymentFixture,
  createdOrderFixture,
  getProductFixture,
  ordersFixture,
  paymentFixture,
  productsFixture,
  userFixture,
} from '../fixtures';

const authPayload = {
  accessToken: 'access-token-1',
  user: userFixture,
};

export const handlers = [
  rest.get('*/store/users/-1/products', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(productsFixture));
  }),

  rest.get('*/store/users/:userId/products/:id', (req, res, ctx) => {
    const id = parseInt(req.params.id as string, 10);
    const product = Number.isFinite(id) ? getProductFixture(id) : undefined;

    if (!product) {
      return res(ctx.status(404), ctx.json({ message: 'Product not found' }));
    }

    return res(ctx.status(200), ctx.json(product));
  }),

  rest.post('*/store/auth/login', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(authPayload));
  }),

  rest.post('*/store/auth/register', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(authPayload));
  }),

  rest.post('*/store/auth/refresh', (_req, res, ctx) => {
    return res(
      ctx.status(200),
      ctx.json({
        accessToken: 'access-token-refreshed',
        user: userFixture,
      }),
    );
  }),

  rest.post('*/store/auth/logout', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json({ message: 'Logged out' }));
  }),

  rest.get('*/store/me/info', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(userFixture));
  }),

  rest.put('*/store/me/info', (req, res, ctx) => {
    const body = req.body as Partial<typeof userFixture> | undefined;

    return res(
      ctx.status(200),
      ctx.json({
        ...userFixture,
        firstName: body?.firstName ?? userFixture.firstName,
        lastName: body?.lastName ?? userFixture.lastName,
      }),
    );
  }),

  rest.post('*/store/me/orders', (req, res, ctx) => {
    const body = req.body as { productId?: number; quantity?: number } | undefined;

    const quantity = body?.quantity ?? createdOrderFixture.quantity;
    const amount = createdOrderFixture.product.price * quantity;

    return res(ctx.status(200), ctx.json({ ...createdOrderFixture, quantity, amount }));
  }),

  rest.get('*/store/me/orders', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(ordersFixture));
  }),

  rest.get('*/store/me/orders/:orderId', (req, res, ctx) => {
    const orderId = parseInt(req.params.orderId as string, 10);
    const order = ordersFixture.find((item) => item.id === orderId) ?? createdOrderFixture;
    return res(ctx.status(200), ctx.json(order));
  }),

  rest.post('*/store/me/orders/:orderId/payments', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(paymentFixture));
  }),

  rest.get('*/store/me/orders/:orderId/payments/:paymentId', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(paymentFixture));
  }),

  rest.put('*/store/me/orders/:orderId/payments/:paymentId', (_req, res, ctx) => {
    return res(ctx.status(200), ctx.json(cancelledPaymentFixture));
  }),
];
