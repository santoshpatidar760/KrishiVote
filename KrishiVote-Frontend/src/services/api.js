// API Configuration and Base Service
import axios from 'axios';

// API Base URLs - matching your backend microservices
const API_BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/api';

// Individual service URLs (if direct access needed)
export const SERVICE_URLS = {
  USER_SERVICE: process.env.REACT_APP_USER_SERVICE_URL || 'http://localhost:8081/api',
  FARMER_SERVICE: process.env.REACT_APP_FARMER_SERVICE_URL || 'http://localhost:8082/api',
  CROP_SERVICE: process.env.REACT_APP_CROP_SERVICE_URL || 'http://localhost:8083/api',
  VOTING_SERVICE: process.env.REACT_APP_VOTING_SERVICE_URL || 'http://localhost:8084/api',
  ANALYTICS_SERVICE: process.env.REACT_APP_ANALYTICS_SERVICE_URL || 'http://localhost:8085/api',
  NOTIFICATION_SERVICE: process.env.REACT_APP_NOTIFICATION_SERVICE_URL || 'http://localhost:8086/api',
  API_GATEWAY: process.env.REACT_APP_API_GATEWAY_URL || 'http://localhost:8080/api'
};

// Create axios instance with default configuration
const createApiInstance = (baseURL = API_BASE_URL) => {
  const instance = axios.create({
    baseURL,
    timeout: 30000,
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    }
  });

  // Request interceptor to add auth token
  instance.interceptors.request.use(
    (config) => {
      const token = localStorage.getItem('authToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    (error) => {
      return Promise.reject(error);
    }
  );

  // Response interceptor for error handling
  instance.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401) {
        // Token expired or invalid
        localStorage.removeItem('authToken');
        localStorage.removeItem('userInfo');
        window.location.href = '/login';
      }
      return Promise.reject(error);
    }
  );

  return instance;
};

// Default API instance (via API Gateway)
export const api = createApiInstance();

// Direct service instances (if needed for specific scenarios)
export const userApi = createApiInstance(SERVICE_URLS.USER_SERVICE);
export const farmerApi = createApiInstance(SERVICE_URLS.FARMER_SERVICE);
export const cropApi = createApiInstance(SERVICE_URLS.CROP_SERVICE);
export const votingApi = createApiInstance(SERVICE_URLS.VOTING_SERVICE);
export const analyticsApi = createApiInstance(SERVICE_URLS.ANALYTICS_SERVICE);
export const notificationApi = createApiInstance(SERVICE_URLS.NOTIFICATION_SERVICE);

export default api;
