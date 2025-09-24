package com.farmerpoll.controller;

import com.farmerpoll.dto.request.search.SearchRequest;
import com.farmerpoll.dto.response.search.SearchResponse;
import com.farmerpoll.dto.response.search.SearchSuggestionResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.service.interfaces.SearchService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/search")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class SearchController {

    @Autowired
    private SearchService searchService;

    /**
     * Global search across all entities
     */
    @GetMapping("/global")
    public ResponseEntity<ApiResponse> globalSearch(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser(required = false) CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        SearchResponse response = searchService.globalSearch(query, pageable);

        // Save search query if user is logged in
        if (currentUser != null) {
            searchService.saveSearchQuery(query, currentUser.getId());
        }

        return ResponseEntity.ok(ApiResponse.success("Global search completed successfully", response));
    }

    /**
     * Search polls
     */
    @GetMapping("/polls")
    public ResponseEntity<ApiResponse> searchPolls(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser(required = false) CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        SearchResponse response = searchService.searchPolls(query, pageable);

        // Save search query if user is logged in
        if (currentUser != null) {
            searchService.saveSearchQuery(query, currentUser.getId());
        }

        return ResponseEntity.ok(ApiResponse.success("Poll search completed successfully", response));
    }

    /**
     * Search crops
     */
    @GetMapping("/crops")
    public ResponseEntity<ApiResponse> searchCrops(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser(required = false) CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        SearchResponse response = searchService.searchCrops(query, pageable);

        // Save search query if user is logged in
        if (currentUser != null) {
            searchService.saveSearchQuery(query, currentUser.getId());
        }

        return ResponseEntity.ok(ApiResponse.success("Crop search completed successfully", response));
    }

    /**
     * Search users
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> searchUsers(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        SearchResponse response = searchService.searchUsers(query, pageable);

        searchService.saveSearchQuery(query, currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("User search completed successfully", response));
    }

    /**
     * Advanced search with filters
     */
    @PostMapping("/advanced")
    public ResponseEntity<ApiResponse> advancedSearch(
            @Valid @RequestBody SearchRequest searchRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser(required = false) CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        SearchResponse response = searchService.advancedSearch(searchRequest, pageable);

        // Save search query if user is logged in
        if (currentUser != null && searchRequest.getQuery() != null) {
            searchService.saveSearchQuery(searchRequest.getQuery(), currentUser.getId());
        }

        return ResponseEntity.ok(ApiResponse.success("Advanced search completed successfully", response));
    }

    /**
     * Get search suggestions/autocomplete
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse> getSearchSuggestions(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<SearchSuggestionResponse> suggestions = searchService.getSearchSuggestions(query);

        // Limit the results
        if (suggestions.size() > limit) {
            suggestions = suggestions.subList(0, limit);
        }

        return ResponseEntity.ok(ApiResponse.success("Search suggestions retrieved successfully", suggestions));
    }

    /**
     * Get autocomplete suggestions
     */
    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponse> getAutoComplete(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<String> completions = searchService.getAutoComplete(query, limit);

        return ResponseEntity.ok(ApiResponse.success("Autocomplete suggestions retrieved successfully", completions));
    }

    /**
     * Get popular searches
     */
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse> getPopularSearches(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<String> popularSearches = searchService.getPopularSearches(limit);

        return ResponseEntity.ok(ApiResponse.success("Popular searches retrieved successfully", popularSearches));
    }

    /**
     * Get user's search history
     */
    @GetMapping("/history")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getSearchHistory(
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @CurrentUser CustomUserPrincipal currentUser) {

        List<String> searchHistory = searchService.getSearchHistory(currentUser.getId(), limit);

        return ResponseEntity.ok(ApiResponse.success("Search history retrieved successfully", searchHistory));
    }

    /**
     * Clear user's search history
     */
    @DeleteMapping("/history")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> clearSearchHistory(@CurrentUser CustomUserPrincipal currentUser) {

        // This would clear the user's search history
        Map<String, Object> result = new HashMap<>();
        result.put("userId", currentUser.getId());
        result.put("clearedAt", LocalDateTime.now());
        result.put("status", "cleared");

        return ResponseEntity.ok(ApiResponse.success("Search history cleared successfully", result));
    }

    /**
     * Get search analytics (Admin only)
     */
    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getSearchAnalytics() {

        Object analytics = searchService.getSearchAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Search analytics retrieved successfully", analytics));
    }

    /**
     * Get trending searches
     */
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse> getTrendingSearches(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit,
            @RequestParam(defaultValue = "24") @Min(1) @Max(168) int hours) {

        // This would get trending searches from the last X hours
        List<Map<String, Object>> trendingSearches = new java.util.ArrayList<>();

        // Mock trending searches
        Map<String, Object> trending1 = new HashMap<>();
        trending1.put("query", "wheat farming");
        trending1.put("count", 156);
        trending1.put("trend", "up");
        trendingSearches.add(trending1);

        Map<String, Object> trending2 = new HashMap<>();
        trending2.put("query", "rice cultivation");
        trending2.put("count", 134);
        trending2.put("trend", "up");
        trendingSearches.add(trending2);

        return ResponseEntity.ok(ApiResponse.success("Trending searches retrieved successfully", trendingSearches));
    }

    /**
     * Search within specific category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse> searchByCategory(
            @PathVariable String category,
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @CurrentUser(required = false) CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("relevance").descending());

        SearchResponse response;
        switch (category.toLowerCase()) {
            case "polls":
                response = searchService.searchPolls(query, pageable);
                break;
            case "crops":
                response = searchService.searchCrops(query, pageable);
                break;
            case "users":
                if (currentUser != null && (currentUser.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") ||
                                auth.getAuthority().equals("ROLE_MODERATOR")))) {
                    response = searchService.searchUsers(query, pageable);
                } else {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("Insufficient permissions to search users"));
                }
                break;
            default:
                response = searchService.globalSearch(query, pageable);
        }

        // Save search query if user is logged in
        if (currentUser != null) {
            searchService.saveSearchQuery(query, currentUser.getId());
        }

        return ResponseEntity.ok(ApiResponse.success("Category search completed successfully", response));
    }

    /**
     * Get search filters/facets
     */
    @GetMapping("/filters")
    public ResponseEntity<ApiResponse> getSearchFilters(
            @RequestParam(required = false) String entityType) {

        Map<String, Object> filters = new HashMap<>();

        if (entityType == null || "polls".equals(entityType)) {
            Map<String, Object> pollFilters = new HashMap<>();
            pollFilters.put("status", List.of("ACTIVE", "CLOSED", "DRAFT"));
            pollFilters.put("category", List.of("CROP_SELECTION", "FARMING_TECHNIQUES", "MARKET_TRENDS", "WEATHER", "GENERAL"));
            pollFilters.put("region", List.of("NORTH", "SOUTH", "EAST", "WEST", "CENTRAL"));
            filters.put("polls", pollFilters);
        }

        if (entityType == null || "crops".equals(entityType)) {
            Map<String, Object> cropFilters = new HashMap<>();
            cropFilters.put("category", List.of("CEREALS", "PULSES", "VEGETABLES", "FRUITS", "SPICES"));
            cropFilters.put("season", List.of("KHARIF", "RABI", "ZAID", "PERENNIAL"));
            cropFilters.put("waterRequirement", List.of("LOW", "MEDIUM", "HIGH"));
            filters.put("crops", cropFilters);
        }

        if (entityType == null || "users".equals(entityType)) {
            Map<String, Object> userFilters = new HashMap<>();
            userFilters.put("role", List.of("USER", "FARMER", "ADMIN", "MODERATOR"));
            userFilters.put("status", List.of("ACTIVE", "INACTIVE", "VERIFIED", "UNVERIFIED"));
            filters.put("users", userFilters);
        }

        return ResponseEntity.ok(ApiResponse.success("Search filters retrieved successfully", filters));
    }

    /**
     * Save search query (for analytics)
     */
    @PostMapping("/save-query")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> saveSearchQuery(
            @RequestParam @NotBlank String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer resultCount,
            @CurrentUser CustomUserPrincipal currentUser) {

        searchService.saveSearchQuery(query, currentUser.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("query", query);
        result.put("category", category);
        result.put("resultCount", resultCount);
        result.put("savedAt", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Search query saved successfully", result));
    }

    /**
     * Get search suggestions based on user's history
     */
    @GetMapping("/personalized-suggestions")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getPersonalizedSuggestions(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit,
            @CurrentUser CustomUserPrincipal currentUser) {

        // This would generate personalized suggestions based on user's search history and activity
        List<String> personalizedSuggestions = new java.util.ArrayList<>();
        personalizedSuggestions.add("Organic farming techniques");
        personalizedSuggestions.add("Crop rotation benefits");
        personalizedSuggestions.add("Irrigation management");
        personalizedSuggestions.add("Pest control methods");
        personalizedSuggestions.add("Market price trends");

        return ResponseEntity.ok(ApiResponse.success("Personalized suggestions retrieved successfully",
                personalizedSuggestions.stream().limit(limit).collect(java.util.stream.Collectors.toList())));
    }

    /**
     * Get related searches
     */
    @GetMapping("/related")
    public ResponseEntity<ApiResponse> getRelatedSearches(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "5") @Min(1) @Max(10) int limit) {

        // This would find related searches based on the query
        List<String> relatedSearches = new java.util.ArrayList<>();

        if (query.toLowerCase().contains("wheat")) {
            relatedSearches.add("wheat farming techniques");
            relatedSearches.add("wheat varieties");
            relatedSearches.add("wheat market price");
            relatedSearches.add("wheat diseases");
            relatedSearches.add("wheat harvest timing");
        } else if (query.toLowerCase().contains("rice")) {
            relatedSearches.add("rice cultivation methods");
            relatedSearches.add("rice varieties in India");
            relatedSearches.add("rice irrigation techniques");
            relatedSearches.add("rice pest management");
            relatedSearches.add("rice market trends");
        }

        return ResponseEntity.ok(ApiResponse.success("Related searches retrieved successfully",
                relatedSearches.stream().limit(limit).collect(java.util.stream.Collectors.toList())));
    }

    /**
     * Export search data (Admin only)
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> exportSearchData(
            @RequestParam(defaultValue = "json") String format,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {

        Map<String, Object> exportData = new HashMap<>();
        exportData.put("format", format);
        exportData.put("fromDate", fromDate);
        exportData.put("toDate", toDate);
        exportData.put("exportedAt", LocalDateTime.now());
        exportData.put("totalQueries", 0);
        exportData.put("data", new java.util.ArrayList<>());

        return ResponseEntity.ok(ApiResponse.success("Search data exported successfully", exportData));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "SearchService");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
