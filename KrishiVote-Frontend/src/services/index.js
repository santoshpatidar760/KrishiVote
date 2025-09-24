// Service Layer Index - Export all services for easy importing
import api from './api';
import userService from './userService';
import farmerService from './farmerService';
import cropService from './cropService';
import votingService from './votingService';
import analyticsService from './analyticsService';
import notificationService from './notificationService';

export { default as api } from './api';

// User Service
export { default as userService } from './userService';

// Farmer Service
export { default as farmerService } from './farmerService';

// Crop Service
export { default as cropService } from './cropService';

// Voting Service
export { default as votingService } from './votingService';

// Analytics Service
export { default as analyticsService } from './analyticsService';

// Notification Service
export { default as notificationService } from './notificationService';

// Service Registry - All available services
export const services = {
  user: userService,
  farmer: farmerService,
  crop: cropService,
  voting: votingService,
  analytics: analyticsService,
  notification: notificationService
};

// Helper function to get service by name
export function getService(serviceName) {
  return services[serviceName];
}

// Common error handler for all services
export const handleServiceError = (error) => {
  console.error('Service Error:', error);
  
  if (error.response) {
    // Server responded with error status
    const { status, data } = error.response;
    
    switch (status) {
      case 401:
        // Unauthorized - redirect to login
        localStorage.removeItem('authToken');
        localStorage.removeItem('userInfo');
        window.location.href = '/login';
        break;
      case 403:
        // Forbidden - insufficient permissions
        throw new Error('You do not have permission to perform this action');
      case 404:
        // Not found
        throw new Error('The requested resource was not found');
      case 500:
        // Server error
        throw new Error('An internal server error occurred. Please try again later.');
      default:
        throw new Error(data?.message || 'An unexpected error occurred');
    }
  } else if (error.request) {
    // Network error
    throw new Error('Network error. Please check your internet connection.');
  } else {
    // Other error
    throw new Error(error.message || 'An unexpected error occurred');
  }
};

// API Configuration utilities
export const apiConfig = {
  setAuthToken: (token) => {
    localStorage.setItem('authToken', token);
  },
  
  removeAuthToken: () => {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userInfo');
  },
  
  getAuthToken: () => {
    return localStorage.getItem('authToken');
  },
  
  isAuthenticated: () => {
    return !!localStorage.getItem('authToken');
  }
};

// Service health check utility
export const checkServiceHealth = async () => {
  try {
    const response = await api.get('/health');
    return response.data;
  } catch (error) {
    return { status: 'DOWN', error: error.message };
  }
};

export default services;
