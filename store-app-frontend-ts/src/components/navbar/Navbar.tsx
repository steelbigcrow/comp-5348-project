/**
 * 导航栏组件
 */

import type React from 'react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { clearSession, getSession, logout } from '../../services';
import type { NavbarProps, SessionData } from '../../types';

const Navbar: React.FC<NavbarProps> = ({ className }) => {
  const [isOpen, setIsOpen] = useState<boolean>(false);
  const [sessionData, setSessionData] = useState<SessionData | null>(getSession());
  const navigate = useNavigate();

  const toggleMenu = (): void => {
    setIsOpen(!isOpen);
  };

  const handleLogout = async (): Promise<void> => {
    try {
      await logout();
    } catch {
    } finally {
      clearSession();
      setSessionData(null);
      setIsOpen(false);
      navigate('/login', { replace: true });
    }
  };

  return (
    <nav className={`bg-blue-600 ${className || ''}`}>
      <div className="max-w-6xl mx-auto px-4 py-3 flex justify-between items-center">
        <div className="text-white text-2xl font-bold">
          <Link to="/">Brand</Link>
        </div>
        <div className="hidden md:flex space-x-4">
          {sessionData?.userId ? (
            <>
              <Link to="/order-list" className="text-white hover:bg-blue-500 px-3 py-2 rounded">
                Order List
              </Link>
              <Link to="/profile" className="text-white hover:bg-blue-500 px-3 py-2 rounded">
                Profile
              </Link>
              <button
                type="button"
                onClick={() => {
                  void handleLogout();
                }}
                className="text-white bg-red-500 hover:bg-red-600 px-3 py-2 rounded ml-4"
              >
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="text-white hover:bg-blue-500 px-3 py-2 rounded">
                Login
              </Link>
              <Link to="/register" className="text-white hover:bg-blue-500 px-3 py-2 rounded">
                Register
              </Link>
            </>
          )}
        </div>
        <button
          type="button"
          onClick={toggleMenu}
          className="md:hidden text-white focus:outline-none"
          aria-label="Toggle menu"
        >
          <svg
            className="w-6 h-6"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
            xmlns="http://www.w3.org/2000/svg"
            aria-hidden="true"
          >
            {isOpen ? (
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M6 18L18 6M6 6l12 12"
              />
            ) : (
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth={2}
                d="M4 6h16M4 12h16m-7 6h7"
              />
            )}
          </svg>
        </button>
      </div>
      <div className={`md:hidden ${isOpen ? 'block' : 'hidden'} bg-blue-500`}>
        <Link to="/" className="block text-white hover:bg-blue-500 px-4 py-2">
          Home
        </Link>
        <Link to="/about" className="block text-white hover:bg-blue-500 px-4 py-2">
          About
        </Link>
        <Link to="/services" className="block text-white hover:bg-blue-500 px-4 py-2">
          Services
        </Link>
        <Link to="/contact" className="block text-white hover:bg-blue-500 px-4 py-2">
          Contact
        </Link>
      </div>
    </nav>
  );
};

export default Navbar;
