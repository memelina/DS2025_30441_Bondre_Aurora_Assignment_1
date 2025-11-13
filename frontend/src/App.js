import React, { useState } from 'react';
import './App.css';
import Dashboard from './pages/Dashboard';
import { login as loginApi, register as registerApi, getProfile } from './api/auth';
import { AuthProvider, useAuth } from './context/AuthContext';

function AuthenticatedApp() {
  const { token, user, login, logout, loading } = useAuth();
  const [isLogin, setIsLogin] = useState(true);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('CLIENT');
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!username || !password) {
      setMessage('Please fill in all fields');
      return;
    }

    setSubmitting(true);
    setMessage('');

    try {
      if (isLogin) {
        const data = await loginApi({ username, password });
        if (data.token) {
          // Fetch user profile
          const profile = await getProfile(data.token);
          login(data.token, profile);
          setMessage('✓ Login successful!');
        } else {
          setMessage('✗ No token received');
        }
      } else {
        await registerApi({ username, password, role });
        setMessage('✓ Registration successful! Please login.');
        setIsLogin(true);
      }

      setUsername('');
      setPassword('');
    } catch (err) {
      setMessage('✗ ' + err.message);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="app"><p>Loading...</p></div>;
  }

  if (token && user) {
    return <Dashboard onLogout={logout} />;
  }

  return (
    <div className="app">
      <div className="auth-card">
        <h1>Energy Management System</h1>

        <div className="tab-container">
          <button 
            className={isLogin ? 'active' : ''} 
            onClick={() => setIsLogin(true)}
          >
            Login
          </button>
          <button 
            className={!isLogin ? 'active' : ''} 
            onClick={() => setIsLogin(false)}
          >
            Register
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Username"
            value={username}
            onChange={e => setUsername(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="Password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            required
          />
          {!isLogin && (
            <select value={role} onChange={e => setRole(e.target.value)}>
              <option value="CLIENT">Client</option>
              <option value="ADMIN">Admin</option>
            </select>
          )}
          <button type="submit" disabled={submitting}>
            {submitting ? 'Processing...' : isLogin ? 'Login' : 'Register'}
          </button>
        </form>

        {message && (
          <p className={message.includes('✗') ? 'error' : 'success'}>
            {message}
          </p>
        )}
      </div>
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <AuthenticatedApp />
    </AuthProvider>
  );
}

export default App;