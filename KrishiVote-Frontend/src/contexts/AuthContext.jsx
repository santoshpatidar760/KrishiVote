// Authentication Context and Hooks
import React, { createContext, useContext, useReducer, useEffect } from 'react';
import { userService } from '../services';

// Initial State
const initialState = {
  isAuthenticated: false,
  user: null,
  token: null,
  loading: true,
  error: null
};

// Auth Reducer
const authReducer = (state, action) => {
  switch (action.type) {
    case 'AUTH_START':
      return { ...state, loading: true, error: null };
    
    case 'AUTH_SUCCESS':
      return {
        ...state,
        isAuthenticated: true,
        user: action.payload.user,
        token: action.payload.token,
        loading: false,
        error: null
      };
    
    case 'AUTH_FAILURE':
      return {
        ...state,
        isAuthenticated: false,
        user: null,
        token: null,
        loading: false,
        error: action.payload
      };
    
    case 'LOGOUT':
      return {
        ...initialState,
        loading: false
      };
    
    case 'UPDATE_USER':
      return {
        ...state,
        user: action.payload
      };
    
    case 'CLEAR_ERROR':
      return { ...state, error: null };
    
    default:
      return state;
  }
};

// Create Auth Context
const AuthContext = createContext(null);

// Auth Provider Component
export const AuthProvider = ({ children }) => {
  const [state, dispatch] = useReducer(authReducer, initialState);

  // Initialize authentication state on app load
  useEffect(() => {
    initializeAuth();
  }, []);

  const initializeAuth = async () => {
    dispatch({ type: 'AUTH_START' });
    
    try {
      const token = userService.getToken();
      const userInfo = userService.getCurrentUser();
      
      if (token && userInfo) {
        // Verify token is still valid by fetching user profile
        const user = await userService.getProfile();
        dispatch({
          type: 'AUTH_SUCCESS',
          payload: { user, token }
        });
      } else {
        dispatch({ type: 'LOGOUT' });
      }
    } catch (error) {
      // Token is invalid, clear stored auth data
      userService.logout();
      dispatch({ type: 'LOGOUT' });
    }
  };

  const login = async (email, password) => {
    dispatch({ type: 'AUTH_START' });
    
    try {
      const response = await userService.login({ email, password });
      const user = {
        id: response.id,
        username: response.username,
        email: response.email,
        firstName: '',
        lastName: '',
        roles: response.roles,
        isActive: true,
        createdDate: '',
        lastModifiedDate: ''
      };
      
      dispatch({
        type: 'AUTH_SUCCESS',
        payload: { user, token: response.token }
      });
    } catch (error) {
      dispatch({
        type: 'AUTH_FAILURE',
        payload: error.message || 'Login failed'
      });
      throw error;
    }
  };

  const register = async (userData) => {
    dispatch({ type: 'AUTH_START' });
    
    try {
      const user = await userService.register(userData);
      // Auto-login after successful registration
      await login(userData.email, userData.password);
    } catch (error) {
      dispatch({
        type: 'AUTH_FAILURE',
        payload: error.message || 'Registration failed'
      });
      throw error;
    }
  };

  const logout = () => {
    userService.logout();
    dispatch({ type: 'LOGOUT' });
  };

  const updateUser = async (userData) => {
    try {
      const updatedUser = await userService.updateProfile(userData);
      dispatch({ type: 'UPDATE_USER', payload: updatedUser });
    } catch (error) {
      throw new Error(error.message || 'Failed to update user');
    }
  };

  const clearError = () => {
    dispatch({ type: 'CLEAR_ERROR' });
  };

  const hasRole = (role) => {
    return state.user?.roles.includes(role) || false;
  };

  const isAdmin = () => {
    return hasRole('ADMIN');
  };

  const isFarmer = () => {
    return hasRole('FARMER');
  };

  const refreshToken = async () => {
    try {
      // If your backend supports token refresh
      // const newToken = await userService.refreshToken();
      // Update token in state and localStorage
      console.log('Token refresh not implemented yet');
    } catch (error) {
      // If refresh fails, logout user
      logout();
    }
  };

  const contextValue = {
    ...state,
    login,
    register,
    logout,
    updateUser,
    clearError,
    hasRole,
    isAdmin,
    isFarmer,
    refreshToken
  };

  return (
    <AuthContext.Provider value={contextValue}>
      {children}
    </AuthContext.Provider>
  );
};

// Custom hook to use auth context
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

// Hook for protected routes
export const useRequireAuth = (redirectTo = '/login') => {
  const { isAuthenticated, loading } = useAuth();
  
  useEffect(() => {
    if (!loading && !isAuthenticated) {
      window.location.href = redirectTo;
    }
  }, [isAuthenticated, loading, redirectTo]);
  
  return { isAuthenticated, loading };
};

// Hook for role-based access
export const useRequireRole = (requiredRole, redirectTo = '/unauthorized') => {
  const { isAuthenticated, hasRole, loading } = useAuth();
  const hasRequiredRole = hasRole(requiredRole);
  
  useEffect(() => {
    if (!loading && isAuthenticated && !hasRequiredRole) {
      window.location.href = redirectTo;
    }
  }, [isAuthenticated, hasRequiredRole, loading, redirectTo]);
  
  return { hasRequiredRole, loading };
};

// Hook for admin access
export const useRequireAdmin = (redirectTo = '/unauthorized') => {
  return useRequireRole('ADMIN', redirectTo);
};

// Hook for farmer access
export const useRequireFarmer = (redirectTo = '/unauthorized') => {
  return useRequireRole('FARMER', redirectTo);
};

export default AuthContext;
