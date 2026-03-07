import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Navbar from './navbar';

const mockLogout = jest.fn();
const mockNavigate = jest.fn();

jest.mock('../../services/user.service', () => ({
  __esModule: true,
  default: {
    logout: (...args) => mockLogout(...args),
  },
}));

jest.mock('react-router-dom', () => ({
  ...jest.requireActual('react-router-dom'),
  useNavigate: () => mockNavigate,
}));

describe('Navbar', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    sessionStorage.clear();
  });

  it('calls logout, clears auth session, and navigates to login', async () => {
    sessionStorage.setItem(
      'authSession',
      JSON.stringify({
        userId: 4,
        accessToken: 'logout-token',
        user: { id: 4 },
      }),
    );
    sessionStorage.setItem('userId', '4');
    mockLogout.mockResolvedValueOnce({ status: 200 });

    render(
      <MemoryRouter>
        <Navbar />
      </MemoryRouter>,
    );

    fireEvent.click(screen.getByRole('button', { name: /logout/i }));

    await waitFor(() => {
      expect(mockLogout).toHaveBeenCalled();
      expect(sessionStorage.getItem('authSession')).toBeNull();
      expect(sessionStorage.getItem('userId')).toBeNull();
      expect(mockNavigate).toHaveBeenCalledWith('/login', { replace: true });
    });
  });
});
