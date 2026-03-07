import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Login from './Login';

const mockLogin = jest.fn();
const mockNavigate = jest.fn();

jest.mock('../../../services/user.service', () => ({
  __esModule: true,
  default: {
    login: (...args) => mockLogin(...args),
  },
}));

jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('Login', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    sessionStorage.clear();
  });

  it('stores the JWT auth session and navigates home after login', async () => {
    mockLogin.mockResolvedValueOnce({
      status: 200,
      data: {
        accessToken: 'access-token',
        user: {
          id: 5,
          firstName: 'Ada',
          lastName: 'Lovelace',
          email: 'ada@example.com',
        },
      },
    });

    render(
      <MemoryRouter>
        <Login />
      </MemoryRouter>,
    );

    fireEvent.change(screen.getByLabelText(/email/i), {
      target: { value: 'ada@example.com' },
    });
    fireEvent.change(screen.getByLabelText(/password/i), {
      target: { value: 'secret' },
    });
    fireEvent.click(screen.getByRole('button', { name: /login/i }));

    await waitFor(() => {
      expect(sessionStorage.getItem('authSession')).toContain('access-token');
      expect(sessionStorage.getItem('userId')).toBe('5');
      expect(mockNavigate).toHaveBeenCalledWith('/', { replace: true });
    });
  });
});
