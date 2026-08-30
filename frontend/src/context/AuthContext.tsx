import React, { createContext, useContext, useState, useEffect } from 'react';
import { User } from '../types';
import { authApi } from '../services/api';

interface AuthContextType {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isAuthority: boolean;
  isAdmin: boolean;
  login: (email: string, pass: string) => Promise<void>;
  register: (data: { email: string; password: string; fullName: string; role?: string; phone?: string; organization?: string }) => Promise<void>;
  logout: () => void;
  loginAsDemo: (type: 'citizen' | 'authority' | 'admin') => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(() => {
    const cached = localStorage.getItem('ecowardos_user');
    return cached ? JSON.parse(cached) : null;
  });
  const [token, setToken] = useState<string | null>(() => {
    return localStorage.getItem('ecowardos_token');
  });

  useEffect(() => {
    if (token) {
      authApi.getMe()
        .then((u) => {
          setUser(u);
          localStorage.setItem('ecowardos_user', JSON.stringify(u));
        })
        .catch(() => {
          logout();
        });
    }
  }, [token]);

  const login = async (email: string, pass: string) => {
    const res = await authApi.login(email, pass);
    setToken(res.token);
    setUser(res.user);
    localStorage.setItem('ecowardos_token', res.token);
    localStorage.setItem('ecowardos_user', JSON.stringify(res.user));
  };

  const register = async (data: { email: string; password: string; fullName: string; role?: string; phone?: string; organization?: string }) => {
    const res = await authApi.register(data);
    setToken(res.token);
    setUser(res.user);
    localStorage.setItem('ecowardos_token', res.token);
    localStorage.setItem('ecowardos_user', JSON.stringify(res.user));
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('ecowardos_token');
    localStorage.removeItem('ecowardos_user');
  };

  const loginAsDemo = async (type: 'citizen' | 'authority' | 'admin') => {
    const email = type === 'citizen' ? 'citizen@ecowardos.org'
      : type === 'authority' ? 'authority@ecowardos.org'
      : 'admin@ecowardos.org';
    await login(email, 'Password123!');
  };

  const refreshUser = async () => {
    if (token) {
      const u = await authApi.getMe();
      setUser(u);
      localStorage.setItem('ecowardos_user', JSON.stringify(u));
    }
  };

  const isAuthority = user?.role === 'ROLE_AUTHORITY' || user?.role === 'ROLE_ADMIN';
  const isAdmin = user?.role === 'ROLE_ADMIN';

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: !!user,
        isAuthority,
        isAdmin,
        login,
        register,
        logout,
        loginAsDemo,
        refreshUser,
      }}
    >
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
