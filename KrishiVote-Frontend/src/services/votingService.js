// Voting Service API - matching your backend VotingController endpoints
import { api } from './api';

class VotingService {
  // Poll Management
  async createPoll(pollData) {
    const response = await api.post('/voting/polls', pollData);
    return response.data;
  }

  async getPollById(pollId) {
    const response = await api.get(`/voting/polls/${pollId}`);
    return response.data;
  }

  async updatePoll(pollId, pollData) {
    const response = await api.put(`/voting/polls/${pollId}`, pollData);
    return response.data;
  }

  async deletePoll(pollId) {
    await api.delete(`/voting/polls/${pollId}`);
  }

  async getAllPolls(page = 0, size = 20, sortBy = 'createdDate', sortDir = 'desc') {
    const response = await api.get('/voting/polls', {
      params: { page, size, sortBy, sortDir }
    });
    return response.data;
  }

  async getActivePolls(page = 0, size = 20) {
    const response = await api.get('/voting/polls/active', {
      params: { page, size }
    });
    return response.data;
  }

  async getPollsByCategory(category, page = 0, size = 20) {
    const response = await api.get(`/voting/polls/category/${category}`, {
      params: { page, size }
    });
    return response.data;
  }

  async getPollsByUser(userId, page = 0, size = 20) {
    const response = await api.get(`/voting/polls/user/${userId}`, {
      params: { page, size }
    });
    return response.data;
  }

  async searchPolls(query, page = 0, size = 20) {
    const response = await api.get('/voting/polls/search', {
      params: { query, page, size }
    });
    return response.data;
  }

  // Poll Status Management
  async activatePoll(pollId) {
    const response = await api.put(`/voting/polls/${pollId}/activate`);
    return response.data;
  }

  async closePoll(pollId) {
    const response = await api.put(`/voting/polls/${pollId}/close`);
    return response.data;
  }

  async cancelPoll(pollId) {
    const response = await api.put(`/voting/polls/${pollId}/cancel`);
    return response.data;
  }

  // Voting Operations
  async vote(voteData) {
    const response = await api.post('/voting/vote', voteData);
    return response.data;
  }

  async getUserVote(pollId) {
    try {
      const response = await api.get(`/voting/polls/${pollId}/my-vote`);
      return response.data;
    } catch (error) {
      return null; // User hasn't voted yet
    }
  }

  async updateVote(voteId, voteData) {
    const response = await api.put(`/voting/votes/${voteId}`, voteData);
    return response.data;
  }

  async deleteVote(voteId) {
    await api.delete(`/voting/votes/${voteId}`);
  }

  async getPollVotes(pollId, page = 0, size = 20) {
    const response = await api.get(`/voting/polls/${pollId}/votes`, {
      params: { page, size }
    });
    return response.data;
  }

  // Comments Management
  async addComment(commentData) {
    const response = await api.post('/voting/comments', commentData);
    return response.data;
  }

  async getPollComments(pollId, page = 0, size = 20) {
    const response = await api.get(`/voting/polls/${pollId}/comments`, {
      params: { page, size }
    });
    return response.data;
  }

  async updateComment(commentId, comment) {
    const response = await api.put(`/voting/comments/${commentId}`, { comment });
    return response.data;
  }

  async deleteComment(commentId) {
    await api.delete(`/voting/comments/${commentId}`);
  }

  async likeComment(commentId) {
    const response = await api.post(`/voting/comments/${commentId}/like`);
    return response.data;
  }

  async dislikeComment(commentId) {
    const response = await api.post(`/voting/comments/${commentId}/dislike`);
    return response.data;
  }

  // Analytics
  async getPollAnalytics(pollId) {
    const response = await api.get(`/voting/polls/${pollId}/analytics`);
    return response.data;
  }

  async getVotingStats() {
    const response = await api.get('/voting/stats');
    return response.data;
  }

  async getUserVotingHistory(userId, page = 0, size = 20) {
    const response = await api.get(`/voting/users/${userId}/votes`, {
      params: { page, size }
    });
    return response.data;
  }

  // Poll Categories and Tags
  async getPollCategories() {
    const response = await api.get('/voting/categories');
    return response.data;
  }

  async getPopularTags(limit = 20) {
    const response = await api.get('/voting/tags/popular', {
      params: { limit }
    });
    return response.data;
  }

  async getPollsByTag(tag, page = 0, size = 20) {
    const response = await api.get(`/voting/polls/tag/${tag}`, {
      params: { page, size }
    });
    return response.data;
  }

  // Recommendations
  async getRecommendedPolls(page = 0, size = 10) {
    const response = await api.get('/voting/polls/recommended', {
      params: { page, size }
    });
    return response.data;
  }

  async getTrendingPolls(period = 'weekly', page = 0, size = 10) {
    const response = await api.get('/voting/polls/trending', {
      params: { period, page, size }
    });
    return response.data;
  }

  // Export and Reporting
  async exportPollResults(pollId, format = 'csv') {
    const response = await api.get(`/voting/polls/${pollId}/export/${format}`, {
      responseType: 'blob'
    });
    return response.data;
  }

  async exportVotingData(startDate, endDate, format = 'csv') {
    const params = { format };
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;

    const response = await api.get('/voting/export', {
      params,
      responseType: 'blob'
    });
    return response.data;
  }

  // Advanced Filtering
  async getFilteredPolls(filters) {
    const response = await api.get('/voting/polls/filter', {
      params: filters
    });
    return response.data;
  }

  // Real-time updates
  subscribeToLiveUpdates(pollId, callback) {
    // WebSocket or Server-Sent Events implementation would go here
    // For now, return a dummy unsubscribe function
    return () => {};
  }
}

export default new VotingService();
