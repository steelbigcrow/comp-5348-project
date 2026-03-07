import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Register from './Register';

const mockCreate = jest.fn();
const mockNavigate = jest.fn();

jest.mock('../../../services/user.service', () => ({
  __esModule: true,
  default: {
    create: (...args) => mockCreate(...args),
  },
}));

jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('Register', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    sessionStorage.clear();
  });

  it('stores the JWT auth session and navigates home after register', async () => {
    mockCreate.mockResolvedValueOnce({
      status: 200,
      data: {
        accessToken: 'register-token',
        user: {
          id: 6,
          firstName: 'Grace',
          lastName: 'Hopper',
          email: 'grace@example.com',
        },
      },
    });

    render(
      <MemoryRouter>
        <Register />
      </MemoryRouter>,
    );

    fireEvent.change(screen.getByLabelText(/first name/i), {
      target: { value: 'Grace' },
    });
    fireEvent.change(screen.getByLabelText(/last name/i), {
      target: { value: 'Hopper' },
    });
    fireEvent.change(screen.getByLabelText(/email/i), {
      target: { value: 'grace@example.com' },
    });
    fireEvent.change(screen.getByLabelText(/password/i), {
      target: { value: 'secret' },
    });
    fireEvent.click(screen.getByRole('button', { name: /register/i }));

    await waitFor(() => {
      expect(sessionStorage.getItem('authSession')).toContain('register-token');
      expect(sessionStorage.getItem('userId')).toBe('6');
      expect(mockNavigate).toHaveBeenCalledWith('/', { replace: true });
    });
  });
});
