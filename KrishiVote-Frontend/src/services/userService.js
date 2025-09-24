// User Service API - matching your backend UserController endpoints
import { api } from './api';

class UserService {
  // Authentication endpoints
  async register(userData) {
    const response = await api.post('/users/register', userData);
    return response.data;
  }

  async login(credentials) {
    const response = await api.post('/users/login', credentials);
    if (response.data.token) {
      localStorage.setItem('authToken', response.data.token);
      localStorage.setItem('userInfo', JSON.stringify({
        id: response.data.id,
        username: response.data.username,
        email: response.data.email,
        roles: response.data.roles
      }));
    }
    return response.data;
  }

  async logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('userInfo');
    // Call backend logout if implemented
    try {
      await api.post('/users/logout');
    } catch (error) {
      console.log('Logout API call failed, but local cleanup completed');
    }
  }

  // User management endpoints (matching your UserController)
  async getUserById(id) {
    const response = await api.get(`/users/${id}`);
    return response.data;
  }

  async getUserByEmail(email) {
    const response = await api.get(`/users/email/${email}`);
    return response.data;
  }

  async getUserByUsername(username) {
    const response = await api.get(`/users/username/${username}`);
    return response.data;
  }

  async updateUser(id, userData) {
    const response = await api.put(`/users/${id}`, userData);
    return response.data;
  }

  async deleteUser(id) {
    await api.delete(`/users/${id}`);
  }

  async changePassword(userId, passwordData) {
    await api.put(`/users/${userId}/change-password`, passwordData);
  }

  // Admin endpoints
  async getAllUsers(page = 0, size = 20, sortBy = 'id', sortDir = 'asc') {
    const response = await api.get('/users', {
      params: { page, size, sortBy, sortDir }
    });
    return response.data;
  }

  async searchUsers(searchTerm, page = 0, size = 20) {
    const response = await api.get('/users/search', {
      params: { searchTerm, page, size }
    });
    return response.data;
  }

  async activateUser(id) {
    const response = await api.put(`/users/${id}/activate`);
    return response.data;
  }

  async deactivateUser(id) {
    const response = await api.put(`/users/${id}/deactivate`);
    return response.data;
  }

  // Utility methods
  getCurrentUser() {
    const userInfo = localStorage.getItem('userInfo');
    return userInfo ? JSON.parse(userInfo) : null;
  }

  getToken() {
    return localStorage.getItem('authToken');
  }

  isAuthenticated() {
    return !!this.getToken();
  }

  hasRole(role) {
    const user = this.getCurrentUser();
    return user ? user.roles.includes(role) : false;
  }

  isAdmin() {
    return this.hasRole('ADMIN');
  }

  isFarmer() {
    return this.hasRole('FARMER');
  }

  // Profile management
  async updateProfile(userData) {
    const currentUser = this.getCurrentUser();
    if (!currentUser) throw new Error('User not authenticated');
    
    const response = await this.updateUser(currentUser.id, userData);
    
    // Update local storage
    const updatedUserInfo = { ...currentUser, ...userData };
    localStorage.setItem('userInfo', JSON.stringify(updatedUserInfo));
    
    return response;
  }

  async getProfile() {
    const currentUser = this.getCurrentUser();
    if (!currentUser) throw new Error('User not authenticated');
    
    return this.getUserById(currentUser.id);
  }
}

export default new UserService();
