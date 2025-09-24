// Crop Service API - matching your backend CropController endpoints
import { api } from './api';

class CropService {
  // Basic CRUD operations
  async createCrop(cropData) {
    const response = await api.post('/crops', cropData);
    return response.data;
  }

  async getCropById(id) {
    const response = await api.get(`/crops/${id}`);
    return response.data;
  }

  async getCropByCode(cropCode) {
    const response = await api.get(`/crops/code/${cropCode}`);
    return response.data;
  }

  async updateCrop(id, cropData) {
    const response = await api.put(`/crops/${id}`, cropData);
    return response.data;
  }

  async deleteCrop(id) {
    await api.delete(`/crops/${id}`);
  }

  // Listing and filtering
  async getAllCrops(page = 0, size = 20, sortBy = 'cropName', sortDir = 'asc') {
    const response = await api.get('/crops', {
      params: { page, size, sortBy, sortDir }
    });
    return response.data;
  }

  async searchCrops(name) {
    const response = await api.get('/crops/search', {
      params: { name }
    });
    return response.data;
  }

  async getFilteredCrops(soilType, season, category, page = 0, size = 20, sortBy = 'cropName', sortDir = 'asc') {
    const params = { page, size, sortBy, sortDir };
    if (soilType) params.soilType = soilType;
    if (season) params.season = season;
    if (category) params.category = category;

    const response = await api.get('/crops/filter', { params });
    return response.data;
  }

  // Category and season specific
  async getCropsByCategory(category) {
    const response = await api.get(`/crops/category/${category}`);
    return response.data;
  }

  async getCropsBySeason(season) {
    const response = await api.get(`/crops/season/${season}`);
    return response.data;
  }

  async getCropsByRegion(region) {
    const response = await api.get(`/crops/region/${region}`);
    return response.data;
  }

  async getCropsBySoilType(soilType) {
    const response = await api.get(`/crops/soil-type/${soilType}`);
    return response.data;
  }

  // Crop recommendations
  async getCropRecommendations(requestData) {
    const response = await api.post('/crops/recommendations', requestData);
    return response.data;
  }

  async getPersonalizedRecommendations(farmerId) {
    const response = await api.get(`/crops/recommendations/farmer/${farmerId}`);
    return response.data;
  }

  // Statistics and analytics
  async getCropStats() {
    const response = await api.get('/crops/stats');
    return response.data;
  }

  async getPopularCrops(limit = 10) {
    const response = await api.get('/crops/popular', {
      params: { limit }
    });
    return response.data;
  }

  async getCropsPriceRange(category) {
    const response = await api.get('/crops/price-range', {
      params: category ? { category } : {}
    });
    return response.data;
  }

  // Crop management utilities
  async activateCrop(id) {
    const response = await api.put(`/crops/${id}/activate`);
    return response.data;
  }

  async deactivateCrop(id) {
    const response = await api.put(`/crops/${id}/deactivate`);
    return response.data;
  }

  async bulkUpdateCrops(cropIds, updateData) {
    const response = await api.put('/crops/bulk-update', {
      cropIds,
      updateData
    });
    return response.data;
  }

  // Market price updates
  async updateCropPrice(id, newPrice) {
    const response = await api.put(`/crops/${id}/price`, { marketPrice: newPrice });
    return response.data;
  }

  async updateMultipleCropPrices(priceUpdates) {
    const response = await api.put('/crops/bulk-price-update', { priceUpdates });
    return response.data;
  }

  // Crop information helpers
  async getCropCategories() {
    const response = await api.get('/crops/categories');
    return response.data;
  }

  async getSeasons() {
    const response = await api.get('/crops/seasons');
    return response.data;
  }

  async getSoilTypes() {
    const response = await api.get('/crops/soil-types');
    return response.data;
  }

  async getRegions() {
    const response = await api.get('/crops/regions');
    return response.data;
  }

  // Export functionality
  async exportCropsData(format = 'csv', filters) {
    const response = await api.get(`/crops/export/${format}`, {
      params: filters,
      responseType: 'blob'
    });
    return response.data;
  }

  // Image upload
  async uploadCropImage(cropId, imageFile) {
    const formData = new FormData();
    formData.append('image', imageFile);
    
    const response = await api.post(`/crops/${cropId}/image`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  }

  // Search with advanced filters
  async advancedSearch(searchParams) {
    const response = await api.get('/crops/advanced-search', {
      params: searchParams
    });
    return response.data;
  }
}

export default new CropService();
