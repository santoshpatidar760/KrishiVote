package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.search.GlobalSearchRequest;
import com.farmerpoll.dto.request.search.AdvancedSearchRequest;
import com.farmerpoll.dto.response.search.SearchResponse;
import com.farmerpoll.dto.response.search.SearchSuggestionResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface SearchService {

    /**
     * Global search across all entities
     */
    SearchResponse globalSearch(GlobalSearchRequest request, Pageable pageable);

    /**
     * Quick search with suggestions
     */
    SearchResponse quickSearch(String query, Integer limit);

    /**
     * Advanced search with filters
     */
    SearchResponse advancedSearch(AdvancedSearchRequest request, Pageable pageable);

    /**
     * Search users
     */
    PagedResponse<Object> searchUsers(String query, Map<String, Object> filters, Pageable pageable);

    /**
     * Search farmers
     */
    PagedResponse<Object> searchFarmers(String query, Map<String, Object> filters, Pageable pageable);

    /**
     * Search polls
     */
    PagedResponse<Object> searchPolls(String query, Map<String, Object> filters, Pageable pageable);

    /**
     * Search crops
     */
    PagedResponse<Object> searchCrops(String query, Map<String, Object> filters, Pageable pageable);

    /**
     * Search by category
     */
    SearchResponse searchByCategory(String category, String query, Pageable pageable);

    /**
     * Search by location
     */
    SearchResponse searchByLocation(String location, String entityType, Pageable pageable);

    /**
     * Search by tags
     */
    SearchResponse searchByTags(List<String> tags, String entityType, Pageable pageable);

    /**
     * Get search suggestions
     */
    List<SearchSuggestionResponse> getSearchSuggestions(String query, String entityType, Integer limit);

    /**
     * Get trending searches
     */
    List<String> getTrendingSearches(Integer limit);

    /**
     * Get popular search terms
     */
    List<String> getPopularSearchTerms(Integer limit);

    /**
     * Get recent searches for user
     */
    List<String> getUserRecentSearches(Long userId, Integer limit);

    /**
     * Save search query
     */
    void saveSearchQuery(Long userId, String query, String entityType, Integer resultCount);

    /**
     * Clear user search history
     */
    void clearUserSearchHistory(Long userId);

    /**
     * Auto-complete search
     */
    List<String> getAutoCompleteResults(String query, String entityType, Integer limit);

    /**
     * Search with spell correction
     */
    SearchResponse searchWithSpellCorrection(String query, Pageable pageable);

    /**
     * Fuzzy search
     */
    SearchResponse fuzzySearch(String query, Double similarity, Pageable pageable);

    /**
     * Search within radius
     */
    SearchResponse searchWithinRadius(Double latitude, Double longitude, Double radiusKm, String entityType, Pageable pageable);

    /**
     * Faceted search
     */
    Object getFacetedSearchResults(String query, List<String> facets);

    /**
     * Get search analytics
     */
    Object getSearchAnalytics(java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Get search performance metrics
     */
    Object getSearchPerformanceMetrics();

    /**
     * Update search index
     */
    void updateSearchIndex(String entityType, Long entityId);

    /**
     * Rebuild search index
     */
    void rebuildSearchIndex(String entityType);

    /**
     * Optimize search index
     */
    void optimizeSearchIndex();

    /**
     * Get search configuration
     */
    Object getSearchConfiguration();

    /**
     * Update search configuration
     */
    void updateSearchConfiguration(Map<String, Object> config);

    /**
     * Export search data
     */
    Object exportSearchData(String dataType, java.time.LocalDate startDate, java.time.LocalDate endDate);

    /**
     * Get search recommendations
     */
    List<Object> getSearchRecommendations(Long userId, Integer limit);

    /**
     * Track search event
     */
    void trackSearchEvent(Long userId, String query, String action, Map<String, Object> metadata);
}
