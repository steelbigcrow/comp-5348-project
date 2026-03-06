/**
 * 登录页面组件
 */

import type { AxiosError } from 'axios';
import type React from 'react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ErrorMessage } from '../../../components';
import { setSession, userService } from '../../../services';
import type {
  FormSubmitHandler,
  InputChangeHandler,
  LoginFormData,
  LoginPageProps,
} from '../../../types';

interface ApiError {
  message?: string;
}

const Login: React.FC<LoginPageProps> = ({ className }) => {
  const [formData, setFormData] = useState<LoginFormData>({
    email: '',
    password: '',
  });
  const [error, setError] = useState<string>('');
  const navigate = useNavigate();

  const handleChange: InputChangeHandler = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit: FormSubmitHandler = (e) => {
    e.preventDefault();

    userService
      .login(formData)
      .then((response) => {
        if (response.status === 200) {
          setSession({
            userId: response.data.user.id,
            accessToken: response.data.accessToken,
            user: response.data.user,
          });
          navigate('/', { replace: true });
        }
      })
      .catch((err: AxiosError<ApiError>) => {
        if (err.response) {
          setError(err.response.data?.message || 'Login failed');
        } else if (err.request) {
          setError('No response from server. Please try again.');
        } else {
          setError('Something went wrong. Please try again.');
        }
      });
  };

  const handleForgotPassword = (e: React.MouseEvent<HTMLButtonElement>): void => {
    e.preventDefault();
    alert('Forgot password feature coming soon!');
  };

  return (
    <div className={`min-h-screen flex justify-center items-center bg-gray-100 ${className || ''}`}>
      {error && <ErrorMessage message={error} onClose={() => setError('')} />}
      <div className="bg-white rounded-lg shadow-md p-8 max-w-md w-full">
        <h2 className="text-2xl font-bold text-center mb-6">Login</h2>
        <form onSubmit={handleSubmit}>
          <div className="mb-4">
            <label htmlFor="email" className="block text-gray-700 font-semibold mb-2">
              Email
            </label>
            <input
              type="email"
              id="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              required
              className="w-full px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>
          <div className="mb-6">
            <label htmlFor="password" className="block text-gray-700 font-semibold mb-2">
              Password
            </label>
            <input
              type="password"
              id="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              required
              className="w-full px-4 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>
          <button
            type="submit"
            className="w-full bg-blue-500 text-white font-semibold py-3 rounded-lg hover:bg-blue-600 transition duration-200"
          >
            Login
          </button>
        </form>
        <div className="text-center mt-4">
          <button
            type="button"
            onClick={handleForgotPassword}
            className="text-blue-500 hover:underline bg-transparent border-none cursor-pointer"
          >
            Forgot Password?
          </button>
        </div>
      </div>
    </div>
  );
};

export default Login;
