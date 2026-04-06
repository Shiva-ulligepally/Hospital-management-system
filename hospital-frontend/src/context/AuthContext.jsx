import React, { createContext, useState, useEffect, useContext } from 'react';
import axiosInstance from '../api/axiosInstance';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const storedUser = localStorage.getItem('user');
    if (token && storedUser) {
      try {
        setUser(JSON.parse(storedUser));
      } catch (e) {
        console.error('Failed to parse stored user:', e);
        localStorage.removeItem('token');
        localStorage.removeItem('user');
      }
    }
    setLoading(false);
  }, []);

  const login = async (email, password) => {
    try {
      // Validate inputs
      if (!email?.trim() || !password?.trim()) {
        throw new Error('Email and password are required');
      }

      const response = await axiosInstance.post('/auth/login', { 
        email: email.trim().toLowerCase(), 
        password 
      });
      
      if (!response.data) {
        throw new Error('No response data received');
      }

      const { success, data, message } = response.data;
      
      if (!success || !data) {
        throw new Error(message || 'Login failed');
      }

      const { token, id, fullName, email: userEmail, roles } = data;
      
      if (!token) {
        throw new Error('No authentication token received');
      }

      if (!id || !userEmail) {
        throw new Error('Invalid user data received from server');
      }

      const rolesArray = Array.isArray(roles) ? roles : (roles ? Object.values(roles) : []);
      
      const userData = { 
        id, 
        fullName: fullName || 'User', 
        email: userEmail, 
        roles: rolesArray 
      };
      
      localStorage.setItem('token', token);
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      
      return userData;
    } catch (error) {
      const errorMessage = 
        error.response?.data?.message || 
        error.response?.data?.error ||
        error.message || 
        'Login failed. Please try again.';
      
      console.error('Login error:', errorMessage);
      throw new Error(errorMessage);
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  if (loading) return <div>Loading authentication...</div>;

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
