// Analytics Service API - for comprehensive analytics and reporting
import { api } from './api';

class AnalyticsService {
  // Overview and Dashboard Analytics
  async getOverview() {
    const response = await api.get('/analytics/overview');
    return response.data;
  }

  async getUserEngagement(period = 'month') {
    const response = await api.get('/analytics/user-engagement', {
      params: { period }
    });
    return response.data;
  }

  // Poll Analytics
  async getPollAnalytics(pollId) {
    const response = await api.get(`/analytics/polls/${pollId}`);
    return response.data;
  }

  async getTopPerformingPolls(period = 'month', limit = 10) {
    const response = await api.get('/analytics/polls/top-performing', {
      params: { period, limit }
    });
    return response.data;
  }

  async getPollTrends(startDate, endDate, groupBy = 'day') {
    const response = await api.get('/analytics/polls/trends', {
      params: { startDate, endDate, groupBy }
    });
    return response.data;
  }

  // Regional Analytics
  async getRegionalAnalytics() {
    const response = await api.get('/analytics/regional');
    return response.data;
  }

  async getStateAnalytics(state) {
    const response = await api.get(`/analytics/regional/state/${state}`);
    return response.data;
  }

  async getDistrictAnalytics(state, district) {
    const response = await api.get(`/analytics/regional/district/${state}/${district}`);
    return response.data;
  }

  // Trend Analysis and Predictions
  async getTrendAnalysis(period = '6months') {
    const response = await api.get('/analytics/trends', {
      params: { period }
    });
    return response.data;
  }

  async getPredictiveAnalytics(metric, horizon = 'month') {
    const response = await api.get('/analytics/predictions', {
      params: { metric, horizon }
    });
    return response.data;
  }

  // System Performance
  async getSystemPerformance() {
    const response = await api.get('/analytics/system/performance');
    return response.data;
  }

  async getServiceHealth() {
    const response = await api.get('/analytics/system/health');
    return response.data;
  }

  async getErrorLogs(level = 'ERROR', limit = 100) {
    const response = await api.get('/analytics/system/logs', {
      params: { level, limit }
    });
    return response.data;
  }

  // Crop Analytics
  async getCropAnalytics() {
    const response = await api.get('/analytics/crops');
    return response.data;
  }

  async getCropTrends(cropName, period = '6months') {
    const response = await api.get(`/analytics/crops/${cropName}/trends`, {
      params: { period }
    });
    return response.data;
  }

  async getCropAdoptionByRegion(cropName) {
    const response = await api.get(`/analytics/crops/${cropName}/regional-adoption`);
    return response.data;
  }

  // User Behavior Analytics
  async getUserBehaviorAnalytics() {
    const response = await api.get('/analytics/user-behavior');
    return response.data;
  }

  async getConversionFunnels() {
    const response = await api.get('/analytics/conversion-funnels');
    return response.data;
  }

  // Custom Analytics Queries
  async executeCustomQuery(query) {
    const response = await api.post('/analytics/custom-query', query);
    return response.data;
  }

  // Real-time Analytics
  async getRealTimeStats() {
    const response = await api.get('/analytics/real-time');
    return response.data;
  }

  subscribeToRealTimeUpdates(callback) {
    // WebSocket implementation for real-time analytics updates
    // This would connect to your backend WebSocket endpoint
    return () => {}; // Unsubscribe function
  }

  // Report Generation
  async generateReport(reportConfig) {
    const response = await api.post('/analytics/reports/generate', reportConfig);
    return response.data;
  }

  async getReportStatus(reportId) {
    const response = await api.get(`/analytics/reports/${reportId}/status`);
    return response.data;
  }

  async downloadReport(reportId) {
    const response = await api.get(`/analytics/reports/${reportId}/download`, {
      responseType: 'blob'
    });
    return response.data;
  }

  async getScheduledReports() {
    const response = await api.get('/analytics/reports/scheduled');
    return response.data;
  }

  // Data Export
  async exportAnalyticsData(dataType, format, filters) {
    const response = await api.get(`/analytics/export/${dataType}`, {
      params: { format, ...filters },
      responseType: 'blob'
    });
    return response.data;
  }

  // Comparative Analytics
  async compareMetrics(metric, periods, groupBy) {
    const response = await api.post('/analytics/compare', {
      metric,
      periods,
      groupBy
    });
    return response.data;
  }

  // Alerts and Monitoring
  async getAnalyticsAlerts() {
    const response = await api.get('/analytics/alerts');
    return response.data;
  }

  async createAlert(alertConfig) {
    const response = await api.post('/analytics/alerts', alertConfig);
    return response.data;
  }
}

export default new AnalyticsService();
