// Farmer Service API - matching your backend FarmerController endpoints
import { api } from './api';

class FarmerService {
  // Farmer registration and management
  async registerFarmer(farmerData) {
    const response = await api.post('/farmers/register', farmerData);
    return response.data;
  }

  async getFarmerById(id) {
    const response = await api.get(`/farmers/${id}`);
    return response.data;
  }

  async getFarmerByFarmerId(farmerId) {
    const response = await api.get(`/farmers/farmer-id/${farmerId}`);
    return response.data;
  }

  async getFarmerByUserId(userId) {
    const response = await api.get(`/farmers/user/${userId}`);
    return response.data;
  }

  async updateFarmer(id, farmerData) {
    const response = await api.put(`/farmers/${id}`, farmerData);
    return response.data;
  }

  async deleteFarmer(id) {
    const response = await api.delete(`/farmers/${id}`);
    return response.data;
  }

  // Farmer listing and search
  async getAllFarmers(page = 0, size = 20, sortBy = 'registrationDate', sortDir = 'desc') {
    const response = await api.get('/farmers', {
      params: { page, size, sortBy, sortDir }
    });
    return response.data;
  }

  async searchFarmers(searchTerm, page = 0, size = 20) {
    const response = await api.get('/farmers/search', {
      params: { searchTerm, page, size }
    });
    return response.data;
  }

  async getFarmersByState(state) {
    const response = await api.get(`/farmers/state/${state}`);
    return response.data;
  }

  async getFarmersByDistrict(district) {
    const response = await api.get(`/farmers/district/${district}`);
    return response.data;
  }

  async getFarmersByVerificationStatus(status) {
    const response = await api.get(`/farmers/verification-status/${status}`);
    return response.data;
  }

  // Farmer verification
  async verifyFarmer(id) {
    const response = await api.put(`/farmers/${id}/verify`);
    return response.data;
  }

  async rejectFarmerVerification(id, reason) {
    const response = await api.put(`/farmers/${id}/reject`, { reason });
    return response.data;
  }

  async activateFarmer(id) {
    const response = await api.put(`/farmers/${id}/activate`);
    return response.data;
  }

  async deactivateFarmer(id) {
    const response = await api.put(`/farmers/${id}/deactivate`);
    return response.data;
  }

  // Statistics and analytics
  async getFarmerStats() {
    const response = await api.get('/farmers/stats');
    return response.data;
  }

  async getFarmersByDateRange(startDate, endDate) {
    const response = await api.get('/farmers/date-range', {
      params: { startDate, endDate }
    });
    return response.data;
  }

  // Farmer profile management
  async updateFarmerProfile(farmerData) {
    // Get current user's farmer profile
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    if (!userInfo.id) throw new Error('User not authenticated');
    
    const farmer = await this.getFarmerByUserId(userInfo.id);
    const updateData = {
      userId: farmer.userId,
      firstName: farmer.firstName,
      lastName: farmer.lastName,
      email: farmer.email,
      phoneNumber: farmer.phoneNumber,
      address: farmer.address,
      district: farmer.district,
      state: farmer.state,
      pincode: farmer.pincode,
      ...farmerData
    };
    return this.updateFarmer(farmer.id, updateData);
  }

  async getFarmerProfile() {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    if (!userInfo.id) throw new Error('User not authenticated');
    
    return this.getFarmerByUserId(userInfo.id);
  }

  // Crop-related farmer operations
  async getFarmersByCrop(cropName) {
    const response = await api.get(`/farmers/crop/${cropName}`);
    return response.data;
  }

  async addCropToFarmer(farmerId, cropName) {
    const response = await api.post(`/farmers/${farmerId}/crops`, { cropName });
    return response.data;
  }

  async removeCropFromFarmer(farmerId, cropName) {
    const response = await api.delete(`/farmers/${farmerId}/crops/${cropName}`);
    return response.data;
  }

  // Utility methods
  async checkFarmerExists(userId) {
    try {
      await this.getFarmerByUserId(userId);
      return true;
    } catch (error) {
      return false;
    }
  }

  async checkFarmerIdExists(farmerId) {
    try {
      await this.getFarmerByFarmerId(farmerId);
      return true;
    } catch (error) {
      return false;
    }
  }

  // Bulk operations
  async bulkVerifyFarmers(farmerIds) {
    const response = await api.post('/farmers/bulk-verify', { farmerIds });
    return response.data;
  }

  async exportFarmersData(format = 'csv') {
    const response = await api.get(`/farmers/export/${format}`, {
      responseType: 'blob'
    });
    return response.data;
  }
}

export default new FarmerService();
