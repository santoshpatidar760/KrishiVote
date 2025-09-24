// Notification Service API - for real-time notifications and communication
import { api } from './api';

class NotificationService {
  // User Notifications
  async getUserNotifications(page = 0, size = 20, unreadOnly = false) {
    const response = await api.get('/notifications', {
      params: { page, size, unreadOnly }
    });
    return response.data;
  }

  async getNotificationById(notificationId) {
    const response = await api.get(`/notifications/${notificationId}`);
    return response.data;
  }

  async markAsRead(notificationId) {
    const response = await api.put(`/notifications/${notificationId}/read`);
    return response.data;
  }

  async markAsUnread(notificationId) {
    const response = await api.put(`/notifications/${notificationId}/unread`);
    return response.data;
  }

  async markAllAsRead() {
    const response = await api.put('/notifications/mark-all-read');
    return response.data;
  }

  async deleteNotification(notificationId) {
    await api.delete(`/notifications/${notificationId}`);
  }

  async getUnreadCount() {
    const response = await api.get('/notifications/unread-count');
    return response.data;
  }

  // Send Notifications
  async sendNotification(userId, notification) {
    const response = await api.post(`/notifications/send/${userId}`, notification);
    return response.data;
  }

  async sendBulkNotification(bulkNotification) {
    const response = await api.post('/notifications/bulk-send', bulkNotification);
    return response.data;
  }

  async sendSystemAlert(title, message, severity) {
    const response = await api.post('/notifications/system-alert', {
      title,
      message,
      severity
    });
    return response.data;
  }

  // Notification Preferences
  async getNotificationPreferences() {
    const response = await api.get('/notifications/preferences');
    return response.data;
  }

  async updateNotificationPreferences(preferences) {
    const response = await api.put('/notifications/preferences', preferences);
    return response.data;
  }

  async enableNotificationType(type) {
    const response = await api.put(`/notifications/preferences/enable/${type}`);
    return response.data;
  }

  async disableNotificationType(type) {
    const response = await api.put(`/notifications/preferences/disable/${type}`);
    return response.data;
  }

  // Push Notification Subscription
  async subscribeToPushNotifications(subscription) {
    const response = await api.post('/notifications/push/subscribe', subscription);
    return response.data;
  }

  async unsubscribeFromPushNotifications() {
    const response = await api.post('/notifications/push/unsubscribe');
    return response.data;
  }

  async testPushNotification() {
    const response = await api.post('/notifications/push/test');
    return response.data;
  }

  // Email Notifications
  async sendEmail(to, subject, content, templateId, variables) {
    const response = await api.post('/notifications/email/send', {
      to,
      subject,
      content,
      templateId,
      variables
    });
    return response.data;
  }

  async sendBulkEmail(recipients, templateId, subject) {
    const response = await api.post('/notifications/email/bulk-send', {
      recipients,
      templateId,
      subject
    });
    return response.data;
  }

  // SMS Notifications
  async sendSMS(phoneNumber, message) {
    const response = await api.post('/notifications/sms/send', {
      phoneNumber,
      message
    });
    return response.data;
  }

  async sendBulkSMS(recipients) {
    const response = await api.post('/notifications/sms/bulk-send', {
      recipients
    });
    return response.data;
  }

  // Templates Management
  async getNotificationTemplates() {
    const response = await api.get('/notifications/templates');
    return response.data;
  }

  async getTemplateById(templateId) {
    const response = await api.get(`/notifications/templates/${templateId}`);
    return response.data;
  }

  async createTemplate(template) {
    const response = await api.post('/notifications/templates', template);
    return response.data;
  }

  async updateTemplate(templateId, template) {
    const response = await api.put(`/notifications/templates/${templateId}`, template);
    return response.data;
  }

  async deleteTemplate(templateId) {
    await api.delete(`/notifications/templates/${templateId}`);
  }

  // Notification Analytics
  async getNotificationStats(startDate, endDate, type) {
    const params = {};
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    if (type) params.type = type;

    const response = await api.get('/notifications/stats', { params });
    return response.data;
  }

  async getDeliveryReport(jobId) {
    const response = await api.get(`/notifications/delivery-report/${jobId}`);
    return response.data;
  }

  // Real-time Notifications
  subscribeToNotifications(callback) {
    // WebSocket or Server-Sent Events implementation
    // This would connect to your backend real-time notification endpoint
    return () => {}; // Unsubscribe function
  }

  // Notification Scheduling
  async scheduleNotification(notification, scheduleDate) {
    const response = await api.post('/notifications/schedule', {
      ...notification,
      scheduleDate
    });
    return response.data;
  }

  async getScheduledNotifications() {
    const response = await api.get('/notifications/scheduled');
    return response.data;
  }

  async cancelScheduledNotification(scheduleId) {
    const response = await api.delete(`/notifications/scheduled/${scheduleId}`);
    return response.data;
  }

  // Notification Automation
  async createAutomationRule(rule) {
    const response = await api.post('/notifications/automation/rules', rule);
    return response.data;
  }

  async getAutomationRules() {
    const response = await api.get('/notifications/automation/rules');
    return response.data;
  }

  async updateAutomationRule(ruleId, updates) {
    const response = await api.put(`/notifications/automation/rules/${ruleId}`, updates);
    return response.data;
  }

  async deleteAutomationRule(ruleId) {
    await api.delete(`/notifications/automation/rules/${ruleId}`);
  }

  // Device Management
  async registerDevice(deviceInfo) {
    const response = await api.post('/notifications/devices/register', deviceInfo);
    return response.data;
  }

  async unregisterDevice(deviceId) {
    const response = await api.delete(`/notifications/devices/${deviceId}`);
    return response.data;
  }

  // Utility Methods
  async testNotificationDelivery(type, recipient) {
    const response = await api.post('/notifications/test', {
      type,
      recipient
    });
    return response.data;
  }

  async getNotificationHistory(startDate, endDate, page = 0, size = 20) {
    const response = await api.get('/notifications/history', {
      params: { startDate, endDate, page, size }
    });
    return response.data;
  }

  // Click Tracking
  async trackNotificationClick(notificationId) {
    await api.post(`/notifications/${notificationId}/click`);
  }

  async trackNotificationOpen(notificationId) {
    await api.post(`/notifications/${notificationId}/open`);
  }
}

export default new NotificationService();
