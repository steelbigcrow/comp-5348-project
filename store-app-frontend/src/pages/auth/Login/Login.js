import { useState } from 'react';
import UserDataService from '../../../services/user.service'
import { useNavigate } from 'react-router-dom';
import ErrorMessage from '../../../components/error/error';
import { setAuthSession } from '../../../util/session_util';

function Login() {

    const [formData, setFormData] = useState({
        firstName: '',
        lastName: '',
        email: '',
        password: '',
    });

    const navigate = useNavigate();
    const [error, setError] = useState('');

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value,
        });
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        UserDataService.login(formData)
            .then(response => {
                if (response.status === 200) {
                    setAuthSession({
                        userId: response.data.user.id,
                        accessToken: response.data.accessToken,
                        user: response.data.user,
                    });
                    navigate('/', { replace: true });
                }
            })
            .catch(error => {
                if (error.response) {
                    console.error("Error response:", error.response.data);
                    setError(error.response.data.message || 'Login failed');
                } else if (error.request) {
                    console.error("No response from server:", error.request);
                    setError('No response from server. Please try again.');
                } else {
                    console.error("Error:", error.message);
                    setError('Something went wrong. Please try again.');
                }
            });
    };

    return (
        <div className="min-h-screen flex justify-center items-center bg-gray-100">
            {error && <ErrorMessage message={error} onClose={() => setError('')} />}
            <div className="bg-white rounded-lg shadow-md p-8 max-w-md w-full">
                <h2 className="text-2xl font-bold text-center mb-6">Login</h2>
                <form onSubmit={handleSubmit}>
                    <div className="mb-4">
                        <label htmlFor="email" className="block text-gray-700 font-semibold mb-2">Email</label>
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
                        <label htmlFor="password" className="block text-gray-700 font-semibold mb-2">Password</label>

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
                    <button type="submit"
                        className="w-full bg-blue-500 text-white font-semibold py-3 rounded-lg hover:bg-blue-600 transition duration-200">Login</button>
                </form>
                <div className="text-center mt-4">
                    <a href="#" className="text-blue-500 hover:underline">Forgot Password?</a>
                </div>
            </div>
        </div>
    );
}

export default Login;
