import type { User } from '../../types';

export const userFixture: User = {
  id: 1,
  firstName: 'Test',
  lastName: 'User',
  email: 'test.user@example.com',
};

export const otherUserFixture: User = {
  id: 999,
  firstName: 'Other',
  lastName: 'User',
  email: 'other.user@example.com',
};

export const authFixture = {
  userId: userFixture.id,
  accessToken: 'access-token',
  user: userFixture,
};

export const refreshedAuthFixture = {
  userId: userFixture.id,
  accessToken: 'refreshed-access-token',
  user: userFixture,
};
