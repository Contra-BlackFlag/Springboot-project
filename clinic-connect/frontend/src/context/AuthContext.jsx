import React, { createContext, useContext, useState } from 'react';
import { api } from '../services/api';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('clinic_connect_user');
    return savedUser ? JSON.parse(savedUser) : null;
  });

  const login = async (credentials) => {
    const response = await api.login(credentials);
    setUser(response);
    localStorage.setItem('clinic_connect_user', JSON.stringify(response));
    return response;
  };

  const register = async (userData) => {
    const response = await api.register(userData);
    setUser(response);
    localStorage.setItem('clinic_connect_user', JSON.stringify(response));
    return response;
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem('clinic_connect_user');
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
