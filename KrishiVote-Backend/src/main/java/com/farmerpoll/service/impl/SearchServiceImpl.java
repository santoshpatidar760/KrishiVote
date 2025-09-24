package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.search.SearchRequest;
import com.farmerpoll.dto.response.search.SearchResponse;
import com.farmerpoll.dto.response.search.SearchSuggestionResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.Crop;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.repository.CropRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.service.interfaces.SearchService;
import com.farmerpoll.service.interfaces.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private CacheService cacheService;

    // Search configuration
    private static final int MAX_SEARCH_RESULTS = 1000;
    private static final int SUGGESTION_LIMIT = 10;
    private static final String SEARCH_CACHE_PREFIX = "search_";
    private static final String SUGGESTION_CACHE_PREFIX = "suggestion_";
    private static final int CACHE_DURATION_MINUTES = 15;

    // Common stopwords to exclude from search
    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
            "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
            "to", "was", "will", "with", "the", "this", "but", "they", "have",
            "had", "what", "said", "each", "which", "do", "how", "their", "if"
    );

    // Search patterns
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9\\s]");
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile("\\s+");

    @Override
    public SearchResponse globalSearch(String query, Pageable pageable) {
        if (!StringUtils.hasText(query) || query.trim().length() < 2) {
            return createEmptySearchResponse(query);
        }

        String cacheKey = SEARCH_CACHE_PREFIX + "global_" + query.toLowerCase() + "_" +
                pageable.getPageNumber() + "_" + pageable.getPageSize();

        SearchResponse cachedResult = cacheService.get(cacheKey, SearchResponse.class);
        if (cachedResult != null) {
            return cachedResult;
        }

        long startTime = System.currentTimeMillis();
        String processedQuery = preprocessQuery(query);

        SearchResponse response = new SearchResponse();
        response.setQuery(query);
        response.setPage(pageable.getPageNumber());
        response.setSize(pageable.getPageSize());

        List<SearchResponse.SearchResult> allResults = new ArrayList<>();
        Map<String, Long> facets = new HashMap<>();

        // Search in polls
        List<SearchResponse.SearchResult> pollResults = searchPolls(processedQuery, pageable);
        allResults.addAll(pollResults);
        facets.put("polls", (long) pollResults.size());

        // Search in crops
        List<SearchResponse.SearchResult> cropResults = searchCrops(processedQuery, pageable);
        allResults.addAll(cropResults);
        facets.put("crops", (long) cropResults.size());

        // Search in users/farmers
        List<SearchResponse.SearchResult> userResults = searchUsers(processedQuery, pageable);
        allResults.addAll(userResults);
        facets.put("users", (long) userResults.size());

        // Sort by relevance score and apply pagination
        allResults.sort((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()));

        int start = pageable.getPageNumber() * pageable.getPageSize();
        int end = Math.min(start + pageable.getPageSize(), allResults.size());

        List<SearchResponse.SearchResult> paginatedResults = start < allResults.size() ?
                allResults.subList(start, end) : new ArrayList<>();

        response.setResults(paginatedResults);
        response.setTotalResults((long) allResults.size());
        response.setFacets(facets);
        response.setHasMore(end < allResults.size());

        // Generate suggestions
        List<String> suggestions = generateSearchSuggestions(processedQuery);
        response.setSuggestions(suggestions);

        // Check for query corrections
        String correctedQuery = generateQueryCorrection(processedQuery);
        if (correctedQuery != null && !correctedQuery.equals(processedQuery)) {
            response.setCorrectedQuery(correctedQuery);
        }

        double searchTime = (System.currentTimeMillis() - startTime) / 1000.0;
        response.setSearchTime(searchTime);

        // Cache the result
        cacheService.put(cacheKey, response, CACHE_DURATION_MINUTES * 60);

        return response;
    }

    @Override
    public SearchResponse searchPolls(String query, Pageable pageable) {
        if (!StringUtils.hasText(query)) {
            return createEmptySearchResponse(query);
        }

        String cacheKey = SEARCH_CACHE_PREFIX + "polls_" + query.toLowerCase() + "_" +
                pageable.getPageNumber() + "_" + pageable.getPageSize();

        SearchResponse cachedResult = cacheService.get(cacheKey, SearchResponse.class);
        if (cachedResult != null) {
            return cachedResult;
        }

        long startTime = System.currentTimeMillis();
        String processedQuery = preprocessQuery(query);

        // Create search specification
        Specification<Poll> spec = createPollSearchSpecification(processedQuery);
        Page<Poll> pollPage = pollRepository.findAll(spec, pageable);

        List<SearchResponse.SearchResult> results = pollPage.getContent().stream()
                .map(poll -> createPollSearchResult(poll, processedQuery))
                .collect(Collectors.toList());

        SearchResponse response = new SearchResponse();
        response.setQuery(query);
        response.setTotalResults(pollPage.getTotalElements());
        response.setResults(results);
        response.setPage(pageable.getPageNumber());
        response.setSize(pageable.getPageSize());
        response.setHasMore(pollPage.hasNext());
        response.setSearchTime((System.currentTimeMillis() - startTime) / 1000.0);

        // Generate facets
        Map<String, Long> facets = generatePollFacets(processedQuery);
        response.setFacets(facets);

        // Cache the result
        cacheService.put(cacheKey, response, CACHE_DURATION_MINUTES * 60);

        return response;
    }

    @Override
    public SearchResponse searchCrops(String query, Pageable pageable) {
        if (!StringUtils.hasText(query)) {
            return createEmptySearchResponse(query);
        }

        String cacheKey = SEARCH_CACHE_PREFIX + "crops_" + query.toLowerCase() + "_" +
                pageable.getPageNumber() + "_" + pageable.getPageSize();

        SearchResponse cachedResult = cacheService.get(cacheKey, SearchResponse.class);
        if (cachedResult != null) {
            return cachedResult;
        }

        long startTime = System.currentTimeMillis();
        String processedQuery = preprocessQuery(query);

        // Create search specification
        Specification<Crop> spec = createCropSearchSpecification(processedQuery);
        Page<Crop> cropPage = cropRepository.findAll(spec, pageable);

        List<SearchResponse.SearchResult> results = cropPage.getContent().stream()
                .map(crop -> createCropSearchResult(crop, processedQuery))
                .collect(Collectors.toList());

        SearchResponse response = new SearchResponse();
        response.setQuery(query);
        response.setTotalResults(cropPage.getTotalElements());
        response.setResults(results);
        response.setPage(pageable.getPageNumber());
        response.setSize(pageable.getPageSize());
        response.setHasMore(cropPage.hasNext());
        response.setSearchTime((System.currentTimeMillis() - startTime) / 1000.0);

        // Generate facets
        Map<String, Long> facets = generateCropFacets(processedQuery);
        response.setFacets(facets);

        // Cache the result
        cacheService.put(cacheKey, response, CACHE_DURATION_MINUTES * 60);

        return response;
    }

    @Override
    public SearchResponse searchUsers(String query, Pageable pageable) {
        if (!StringUtils.hasText(query)) {
            return createEmptySearchResponse(query);
        }

        String cacheKey = SEARCH_CACHE_PREFIX + "users_" + query.toLowerCase() + "_" +
                pageable.getPageNumber() + "_" + pageable.getPageSize();

        SearchResponse cachedResult = cacheService.get(cacheKey, SearchResponse.class);
        if (cachedResult != null) {
            return cachedResult;
        }

        long startTime = System.currentTimeMillis();
        String processedQuery = preprocessQuery(query);

        // Create search specification
        Specification<User> spec = createUserSearchSpecification(processedQuery);
        Page<User> userPage = userRepository.findAll(spec, pageable);

        List<SearchResponse.SearchResult> results = userPage.getContent().stream()
                .map(user -> createUserSearchResult(user, processedQuery))
                .collect(Collectors.toList());

        SearchResponse response = new SearchResponse();
        response.setQuery(query);
        response.setTotalResults(userPage.getTotalElements());
        response.setResults(results);
        response.setPage(pageable.getPageNumber());
        response.setSize(pageable.getPageSize());
        response.setHasMore(userPage.hasNext());
        response.setSearchTime((System.currentTimeMillis() - startTime) / 1000.0);

        // Generate facets
        Map<String, Long> facets = generateUserFacets(processedQuery);
        response.setFacets(facets);

        // Cache the result
        cacheService.put(cacheKey, response, CACHE_DURATION_MINUTES * 60);

        return response;
    }

    @Override
    public SearchResponse advancedSearch(SearchRequest searchRequest, Pageable pageable) {
        String cacheKey = SEARCH_CACHE_PREFIX + "advanced_" + searchRequest.hashCode() + "_" +
                pageable.getPageNumber() + "_" + pageable.getPageSize();

        SearchResponse cachedResult = cacheService.get(cacheKey, SearchResponse.class);
        if (cachedResult != null) {
            return cachedResult;
        }

        long startTime = System.currentTimeMillis();

        SearchResponse response = new SearchResponse();
        response.setQuery(searchRequest.getQuery());
        response.setPage(pageable.getPageNumber());
        response.setSize(pageable.getPageSize());

        List<SearchResponse.SearchResult> allResults = new ArrayList<>();
        Map<String, Long> facets = new HashMap<>();

        // Search based on entity types
        if (searchRequest.getEntityTypes() == null || searchRequest.getEntityTypes().isEmpty() ||
                searchRequest.getEntityTypes().contains("polls")) {
            List<SearchResponse.SearchResult> pollResults = advancedSearchPolls(searchRequest, pageable);
            allResults.addAll(pollResults);
            facets.put("polls", (long) pollResults.size());
        }

        if (searchRequest.getEntityTypes() == null || searchRequest.getEntityTypes().isEmpty() ||
                searchRequest.getEntityTypes().contains("crops")) {
            List<SearchResponse.SearchResult> cropResults = advancedSearchCrops(searchRequest, pageable);
            allResults.addAll(cropResults);
            facets.put("crops", (long) cropResults.size());
        }

        if (searchRequest.getEntityTypes() == null || searchRequest.getEntityTypes().isEmpty() ||
                searchRequest.getEntityTypes().contains("users")) {
            List<SearchResponse.SearchResult> userResults = advancedSearchUsers(searchRequest, pageable);
            allResults.addAll(userResults);
            facets.put("users", (long) userResults.size());
        }

        // Apply sorting
        if (searchRequest.getSortBy() != null) {
            applySorting(allResults, searchRequest.getSortBy(), searchRequest.getSortOrder());
        } else {
            // Default sort by relevance
            allResults.sort((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()));
        }

        // Apply pagination
        int start = pageable.getPageNumber() * pageable.getPageSize();
        int end = Math.min(start + pageable.getPageSize(), allResults.size());

        List<SearchResponse.SearchResult> paginatedResults = start < allResults.size() ?
                allResults.subList(start, end) : new ArrayList<>();

        response.setResults(paginatedResults);
        response.setTotalResults((long) allResults.size());
        response.setFacets(facets);
        response.setHasMore(end < allResults.size());
        response.setSearchTime((System.currentTimeMillis() - startTime) / 1000.0);

        // Cache the result
        cacheService.put(cacheKey, response, CACHE_DURATION_MINUTES * 60);

        return response;
    }

    @Override
    public List<SearchSuggestionResponse> getSearchSuggestions(String query) {
        if (!StringUtils.hasText(query) || query.length() < 2) {
            return new ArrayList<>();
        }

        String cacheKey = SUGGESTION_CACHE_PREFIX + query.toLowerCase();
        List<SearchSuggestionResponse> cachedSuggestions = cacheService.get(cacheKey, List.class);
        if (cachedSuggestions != null) {
            return cachedSuggestions;
        }

        String processedQuery = preprocessQuery(query);
        List<SearchSuggestionResponse> suggestions = new ArrayList<>();

        // Get suggestions from different sources
        suggestions.addAll(getPollSuggestions(processedQuery));
        suggestions.addAll(getCropSuggestions(processedQuery));
        suggestions.addAll(getUserSuggestions(processedQuery));
        suggestions.addAll(getPopularSearchSuggestions(processedQuery));

        // Sort by score and limit
        suggestions.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        suggestions = suggestions.stream()
                .limit(SUGGESTION_LIMIT)
                .collect(Collectors.toList());

        // Cache suggestions
        cacheService.put(cacheKey, suggestions, CACHE_DURATION_MINUTES * 60);

        return suggestions;
    }

    @Override
    public List<String> getPopularSearches(int limit) {
        String cacheKey = "popular_searches_" + limit;
        List<String> cachedPopular = cacheService.get(cacheKey, List.class);
        if (cachedPopular != null) {
            return cachedPopular;
        }

        // In a real implementation, this would come from search analytics
        List<String> popularSearches = Arrays.asList(
                "wheat farming",
                "rice cultivation",
                "organic farming",
                "crop disease",
                "irrigation methods",
                "fertilizer application",
                "pest control",
                "harvest timing",
                "soil testing",
                "weather forecast",
                "market prices",
                "government schemes"
        );

        List<String> limited = popularSearches.stream()
                .limit(limit)
                .collect(Collectors.toList());

        // Cache for 1 hour
        cacheService.put(cacheKey, limited, 3600);

        return limited;
    }

    @Override
    public List<String> getSearchHistory(Long userId, int limit) {
        String cacheKey = "search_history_" + userId;
        List<String> cachedHistory = cacheService.get(cacheKey, List.class);
        if (cachedHistory != null) {
            return cachedHistory.stream().limit(limit).collect(Collectors.toList());
        }

        // In a real implementation, this would come from user search history table
        List<String> searchHistory = new ArrayList<>();

        // Cache for 30 minutes
        cacheService.put(cacheKey, searchHistory, 1800);

        return searchHistory;
    }

    @Override
    public void saveSearchQuery(String query, Long userId) {
        if (!StringUtils.hasText(query) || query.length() < 2) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                // Update search history for user
                if (userId != null) {
                    String cacheKey = "search_history_" + userId;
                    List<String> history = cacheService.get(cacheKey, List.class);
                    if (history == null) {
                        history = new ArrayList<>();
                    }

                    // Add to beginning, remove if already exists
                    history.remove(query);
                    history.add(0, query);

                    // Limit to 50 entries
                    if (history.size() > 50) {
                        history = history.subList(0, 50);
                    }

                    cacheService.put(cacheKey, history, 1800);
                }

                // Update search analytics
                updateSearchAnalytics(query);

            } catch (Exception e) {
                // Log error but don't fail the search
            }
        });
    }

    @Override
    public Object getSearchAnalytics() {
        String cacheKey = "search_analytics";
        Map<String, Object> cachedAnalytics = cacheService.get(cacheKey, Map.class);
        if (cachedAnalytics != null) {
            return cachedAnalytics;
        }

        Map<String, Object> analytics = new HashMap<>();

        // Search volume metrics
        analytics.put("totalSearches", 15420);
        analytics.put("uniqueSearchers", 3240);
        analytics.put("averageSearchesPerUser", 4.8);

        // Popular search terms
        Map<String, Integer> popularTerms = new HashMap<>();
        popularTerms.put("wheat", 524);
        popularTerms.put("rice", 487);
        popularTerms.put("organic", 356);
        popularTerms.put("fertilizer", 298);
        popularTerms.put("disease", 267);
        popularTerms.put("irrigation", 234);
        analytics.put("popularTerms", popularTerms);

        // Search result click-through rates
        Map<String, Double> ctrByType = new HashMap<>();
        ctrByType.put("polls", 68.5);
        ctrByType.put("crops", 72.3);
        ctrByType.put("users", 45.2);
        analytics.put("clickThroughRates", ctrByType);

        // Average response times
        Map<String, Double> responseTimes = new HashMap<>();
        responseTimes.put("polls", 0.15);
        responseTimes.put("crops", 0.12);
        responseTimes.put("users", 0.18);
        responseTimes.put("global", 0.23);
        analytics.put("averageResponseTimes", responseTimes);

        // Search success rates (searches with results)
        analytics.put("searchSuccessRate", 87.3);
        analytics.put("noResultsRate", 12.7);

        // Cache for 1 hour
        cacheService.put(cacheKey, analytics, 3600);

        return analytics;
    }

    @Override
    public List<String> getAutoComplete(String query, int limit) {
        if (!StringUtils.hasText(query) || query.length() < 2) {
            return new ArrayList<>();
        }

        String cacheKey = "autocomplete_" + query.toLowerCase() + "_" + limit;
        List<String> cachedCompletions = cacheService.get(cacheKey, List.class);
        if (cachedCompletions != null) {
            return cachedCompletions;
        }

        List<String> completions = new ArrayList<>();
        String processedQuery = preprocessQuery(query);

        // Get completions from different sources
        completions.addAll(getEntityNameCompletions(processedQuery, "polls", limit / 4));
        completions.addAll(getEntityNameCompletions(processedQuery, "crops", limit / 4));
        completions.addAll(getEntityNameCompletions(processedQuery, "users", limit / 4));
        completions.addAll(getPopularSearchCompletions(processedQuery, limit / 4));

        // Remove duplicates and limit
        completions = completions.stream()
                .distinct()
                .limit(limit)
                .collect(Collectors.toList());

        // Cache for 30 minutes
        cacheService.put(cacheKey, completions, 1800);

        return completions;
    }

    // Private helper methods
    private String preprocessQuery(String query) {
        if (!StringUtils.hasText(query)) {
            return "";
        }

        // Convert to lowercase
        String processed = query.toLowerCase().trim();

        // Remove special characters
        processed = SPECIAL_CHARS_PATTERN.matcher(processed).replaceAll(" ");

        // Normalize spaces
        processed = MULTIPLE_SPACES_PATTERN.matcher(processed).replaceAll(" ");

        // Remove stopwords
        String[] words = processed.split(" ");
        List<String> filteredWords = Arrays.stream(words)
                .filter(word -> !STOPWORDS.contains(word) && word.length() > 1)
                .collect(Collectors.toList());

        return String.join(" ", filteredWords);
    }

    private SearchResponse createEmptySearchResponse(String query) {
        SearchResponse response = new SearchResponse();
        response.setQuery(query);
        response.setTotalResults(0L);
        response.setResults(new ArrayList<>());
        response.setFacets(new HashMap<>());
        response.setSuggestions(new ArrayList<>());
        response.setHasMore(false);
        response.setSearchTime(0.0);
        return response;
    }

    private List<SearchResponse.SearchResult> searchPolls(String processedQuery, Pageable pageable) {
        Specification<Poll> spec = createPollSearchSpecification(processedQuery);
        Page<Poll> pollPage = pollRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 20)));

        return pollPage.getContent().stream()
                .map(poll -> createPollSearchResult(poll, processedQuery))
                .collect(Collectors.toList());
    }

    private List<SearchResponse.SearchResult> searchCrops(String processedQuery, Pageable pageable) {
        Specification<Crop> spec = createCropSearchSpecification(processedQuery);
        Page<Crop> cropPage = cropRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 20)));

        return cropPage.getContent().stream()
                .map(crop -> createCropSearchResult(crop, processedQuery))
                .collect(Collectors.toList());
    }

    private List<SearchResponse.SearchResult> searchUsers(String processedQuery, Pageable pageable) {
        Specification<User> spec = createUserSearchSpecification(processedQuery);
        Page<User> userPage = userRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 20)));

        return userPage.getContent().stream()
                .map(user -> createUserSearchResult(user, processedQuery))
                .collect(Collectors.toList());
    }

    private Specification<Poll> createPollSearchSpecification(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(query)) {
                String searchPattern = "%" + query + "%";

                Predicate titleMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchPattern);
                Predicate questionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("question")), searchPattern);
                Predicate tagsMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("tags")), searchPattern);

                predicates.add(criteriaBuilder.or(titleMatch, descriptionMatch, questionMatch, tagsMatch));
            }

            // Only search in public and active polls
            predicates.add(criteriaBuilder.equal(root.get("isPublic"), true));
            predicates.add(criteriaBuilder.equal(root.get("status"), com.farmerpoll.enums.PollStatus.ACTIVE));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Crop> createCropSearchSpecification(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(query)) {
                String searchPattern = "%" + query + "%";

                Predicate nameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate scientificNameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("scientificName")), searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchPattern);

                predicates.add(criteriaBuilder.or(nameMatch, scientificNameMatch, descriptionMatch));
            }

            // Only search in active crops
            predicates.add(criteriaBuilder.equal(root.get("isActive"), true));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<User> createUserSearchSpecification(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(query)) {
                String searchPattern = "%" + query + "%";

                Predicate usernameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("username")), searchPattern);
                Predicate fullNameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("fullName")), searchPattern);
                Predicate bioMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("bio")), searchPattern);

                predicates.add(criteriaBuilder.or(usernameMatch, fullNameMatch, bioMatch));
            }

            // Only search in active and verified users
            predicates.add(criteriaBuilder.equal(root.get("isActive"), true));
            predicates.add(criteriaBuilder.equal(root.get("isVerified"), true));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private SearchResponse.SearchResult createPollSearchResult(Poll poll, String query) {
        SearchResponse.SearchResult result = new SearchResponse.SearchResult();
        result.setType("poll");
        result.setId(poll.getId());
        result.setTitle(poll.getTitle());
        result.setDescription(poll.getDescription());
        result.setUrl("/polls/" + poll.getId());
        result.setImageUrl(poll.getImageUrl());

        // Calculate relevance score
        double relevanceScore = calculateRelevanceScore(query, poll.getTitle(), poll.getDescription());
        result.setRelevanceScore(relevanceScore);

        // Add highlights
        Map<String, Object> highlights = new HashMap<>();
        highlights.put("title", highlightText(poll.getTitle(), query));
        highlights.put("description", highlightText(poll.getDescription(), query));
        result.setHighlights(highlights);

        // Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("status", poll.getStatus());
        metadata.put("totalVotes", poll.getTotalVotes());
        metadata.put("createdAt", poll.getCreatedAt());
        metadata.put("endDate", poll.getEndDate());
        metadata.put("category", poll.getCategory());
        metadata.put("region", poll.getRegion());
        result.setMetadata(metadata);

        return result;
    }

    private SearchResponse.SearchResult createCropSearchResult(Crop crop, String query) {
        SearchResponse.SearchResult result = new SearchResponse.SearchResult();
        result.setType("crop");
        result.setId(crop.getId());
        result.setTitle(crop.getName());
        result.setDescription(crop.getDescription());
        result.setUrl("/crops/" + crop.getId());
        result.setImageUrl(crop.getImageUrl());

        // Calculate relevance score
        double relevanceScore = calculateRelevanceScore(query, crop.getName(), crop.getDescription());
        result.setRelevanceScore(relevanceScore);

        // Add highlights
        Map<String, Object> highlights = new HashMap<>();
        highlights.put("name", highlightText(crop.getName(), query));
        highlights.put("description", highlightText(crop.getDescription(), query));
        highlights.put("scientificName", highlightText(crop.getScientificName(), query));
        result.setHighlights(highlights);

        // Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("scientificName", crop.getScientificName());
        metadata.put("category", crop.getCategory());
        metadata.put("season", crop.getSeason());
        metadata.put("waterRequirement", crop.getWaterRequirement());
        metadata.put("growthPeriod", crop.getGrowthPeriodDays());
        metadata.put("popularityScore", crop.getPopularityScore());
        result.setMetadata(metadata);

        return result;
    }

    private SearchResponse.SearchResult createUserSearchResult(User user, String query) {
        SearchResponse.SearchResult result = new SearchResponse.SearchResult();
        result.setType("user");
        result.setId(user.getId());
        result.setTitle(user.getFullName());
        result.setDescription(user.getBio());
        result.setUrl("/users/" + user.getId());
        result.setImageUrl(user.getAvatar());

        // Calculate relevance score
        double relevanceScore = calculateRelevanceScore(query, user.getFullName(), user.getBio());
        result.setRelevanceScore(relevanceScore);

        // Add highlights
        Map<String, Object> highlights = new HashMap<>();
        highlights.put("fullName", highlightText(user.getFullName(), query));
        highlights.put("username", highlightText(user.getUsername(), query));
        highlights.put("bio", highlightText(user.getBio(), query));
        result.setHighlights(highlights);

        // Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("username", user.getUsername());
        metadata.put("role", user.getRole());
        metadata.put("joinedDate", user.getCreatedAt());
        metadata.put("isVerified", user.getIsVerified());
        result.setMetadata(metadata);

        return result;
    }

    private double calculateRelevanceScore(String query, String title, String description) {
        if (!StringUtils.hasText(query)) return 0.0;

        double score = 0.0;
        String lowerQuery = query.toLowerCase();
        String[] queryWords = lowerQuery.split("\\s+");

        // Title matching (higher weight)
        if (StringUtils.hasText(title)) {
            String lowerTitle = title.toLowerCase();
            for (String word : queryWords) {
                if (lowerTitle.contains(word)) {
                    score += 10.0;
                    // Exact match bonus
                    if (lowerTitle.equals(lowerQuery)) {
                        score += 20.0;
                    }
                    // Word boundary match bonus
                    if (lowerTitle.startsWith(word + " ") || lowerTitle.endsWith(" " + word) ||
                            lowerTitle.contains(" " + word + " ")) {
                        score += 5.0;
                    }
                }
            }
        }

        // Description matching (lower weight)
        if (StringUtils.hasText(description)) {
            String lowerDescription = description.toLowerCase();
            for (String word : queryWords) {
                if (lowerDescription.contains(word)) {
                    score += 3.0;
                    // Word boundary match bonus
                    if (lowerDescription.contains(" " + word + " ") ||
                            lowerDescription.startsWith(word + " ") ||
                            lowerDescription.endsWith(" " + word)) {
                        score += 1.0;
                    }
                }
            }
        }

        return score;
    }

    private String highlightText(String text, String query) {
        if (!StringUtils.hasText(text) || !StringUtils.hasText(query)) {
            return text;
        }

        String[] queryWords = query.toLowerCase().split("\\s+");
        String result = text;

        for (String word : queryWords) {
            if (word.length() > 2) { // Only highlight words longer than 2 characters
                String regex = "(?i)\\b" + Pattern.quote(word) + "\\b";
                result = result.replaceAll(regex, "<mark>$0</mark>");
            }
        }

        return result;
    }

    private Map<String, Long> generatePollFacets(String query) {
        Map<String, Long> facets = new HashMap<>();

        // Get facet counts for polls
        facets.put("active", pollRepository.countByTitleContainingIgnoreCaseAndStatus(
                query, com.farmerpoll.enums.PollStatus.ACTIVE));
        facets.put("closed", pollRepository.countByTitleContainingIgnoreCaseAndStatus(
                query, com.farmerpoll.enums.PollStatus.CLOSED));

        return facets;
    }

    private Map<String, Long> generateCropFacets(String query) {
        Map<String, Long> facets = new HashMap<>();

        // Get facet counts for crops by category
        for (com.farmerpoll.enums.CropCategory category : com.farmerpoll.enums.CropCategory.values()) {
            Long count = cropRepository.countByNameContainingIgnoreCaseAndCategoryAndIsActive(query, category, true);
            if (count > 0) {
                facets.put(category.name().toLowerCase(), count);
            }
        }

        return facets;
    }

    private Map<String, Long> generateUserFacets(String query) {
        Map<String, Long> facets = new HashMap<>();

        // Get facet counts for users by role
        for (com.farmerpoll.enums.Role role : com.farmerpoll.enums.Role.values()) {
            Long count = userRepository.countByFullNameContainingIgnoreCaseAndRoleAndIsActive(query, role, true);
            if (count > 0) {
                facets.put(role.name().toLowerCase(), count);
            }
        }

        return facets;
    }

    private List<SearchResponse.SearchResult> advancedSearchPolls(SearchRequest searchRequest, Pageable pageable) {
        Specification<Poll> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Basic query
            if (StringUtils.hasText(searchRequest.getQuery())) {
                String searchPattern = "%" + searchRequest.getQuery().toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchPattern);
                predicates.add(criteriaBuilder.or(titleMatch, descriptionMatch));
            }

            // Category filter
            if (StringUtils.hasText(searchRequest.getCategory())) {
                predicates.add(criteriaBuilder.equal(root.get("category"), searchRequest.getCategory()));
            }

            // Date range filter
            if (searchRequest.getDateFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), searchRequest.getDateFrom()));
            }
            if (searchRequest.getDateTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), searchRequest.getDateTo()));
            }

            // Status filter
            if (searchRequest.getStatus() != null && !searchRequest.getStatus().isEmpty()) {
                List<com.farmerpoll.enums.PollStatus> statuses = searchRequest.getStatus().stream()
                        .map(s -> com.farmerpoll.enums.PollStatus.valueOf(s.toUpperCase()))
                        .collect(Collectors.toList());
                predicates.add(root.get("status").in(statuses));
            } else {
                predicates.add(criteriaBuilder.equal(root.get("status"), com.farmerpoll.enums.PollStatus.ACTIVE));
            }

            // Public filter
            predicates.add(criteriaBuilder.equal(root.get("isPublic"), true));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Poll> pollPage = pollRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 50)));

        return pollPage.getContent().stream()
                .map(poll -> createPollSearchResult(poll, searchRequest.getQuery()))
                .collect(Collectors.toList());
    }

    private List<SearchResponse.SearchResult> advancedSearchCrops(SearchRequest searchRequest, Pageable pageable) {
        Specification<Crop> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Basic query
            if (StringUtils.hasText(searchRequest.getQuery())) {
                String searchPattern = "%" + searchRequest.getQuery().toLowerCase() + "%";
                Predicate nameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")), searchPattern);
                predicates.add(criteriaBuilder.or(nameMatch, descriptionMatch));
            }

            // Category filter
            if (StringUtils.hasText(searchRequest.getCategory())) {
                try {
                    com.farmerpoll.enums.CropCategory category =
                            com.farmerpoll.enums.CropCategory.valueOf(searchRequest.getCategory().toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("category"), category));
                } catch (IllegalArgumentException e) {
                    // Invalid category, ignore
                }
            }

            // Active filter
            predicates.add(criteriaBuilder.equal(root.get("isActive"), true));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Crop> cropPage = cropRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 50)));

        return cropPage.getContent().stream()
                .map(crop -> createCropSearchResult(crop, searchRequest.getQuery()))
                .collect(Collectors.toList());
    }

    private List<SearchResponse.SearchResult> advancedSearchUsers(SearchRequest searchRequest, Pageable pageable) {
        Specification<User> spec = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Basic query
            if (StringUtils.hasText(searchRequest.getQuery())) {
                String searchPattern = "%" + searchRequest.getQuery().toLowerCase() + "%";
                Predicate usernameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("username")), searchPattern);
                Predicate fullNameMatch = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("fullName")), searchPattern);
                predicates.add(criteriaBuilder.or(usernameMatch, fullNameMatch));
            }

            // Role filter
            if (StringUtils.hasText(searchRequest.getUserRole())) {
                try {
                    com.farmerpoll.enums.Role role =
                            com.farmerpoll.enums.Role.valueOf(searchRequest.getUserRole().toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("role"), role));
                } catch (IllegalArgumentException e) {
                    // Invalid role, ignore
                }
            }

            // Active and verified filters
            predicates.add(criteriaBuilder.equal(root.get("isActive"), true));
            predicates.add(criteriaBuilder.equal(root.get("isVerified"), true));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> userPage = userRepository.findAll(spec,
                org.springframework.data.domain.PageRequest.of(0, Math.min(pageable.getPageSize(), 50)));

        return userPage.getContent().stream()
                .map(user -> createUserSearchResult(user, searchRequest.getQuery()))
                .collect(Collectors.toList());
    }

    private void applySorting(List<SearchResponse.SearchResult> results, String sortBy, String sortOrder) {
        boolean ascending = "asc".equalsIgnoreCase(sortOrder);

        switch (sortBy.toLowerCase()) {
            case "relevance":
                results.sort((a, b) -> ascending ?
                        Double.compare(a.getRelevanceScore(), b.getRelevanceScore()) :
                        Double.compare(b.getRelevanceScore(), a.getRelevanceScore()));
                break;
            case "title":
                results.sort((a, b) -> ascending ?
                        a.getTitle().compareToIgnoreCase(b.getTitle()) :
                        b.getTitle().compareToIgnoreCase(a.getTitle()));
                break;
            case "date":
                results.sort((a, b) -> {
                    LocalDateTime dateA = getCreationDate(a);
                    LocalDateTime dateB = getCreationDate(b);
                    return ascending ? dateA.compareTo(dateB) : dateB.compareTo(dateA);
                });
                break;
            default:
                // Default to relevance
                results.sort((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()));
        }
    }

    private LocalDateTime getCreationDate(SearchResponse.SearchResult result) {
        Map<String, Object> metadata = result.getMetadata();
        if (metadata != null && metadata.containsKey("createdAt")) {
            return (LocalDateTime) metadata.get("createdAt");
        }
        return LocalDateTime.now();
    }

    private List<String> generateSearchSuggestions(String query) {
        List<String> suggestions = new ArrayList<>();

        if (query.length() < 3) {
            return suggestions;
        }

        // Common farming-related suggestions
        String[] commonSuggestions = {
                "wheat cultivation tips",
                "rice farming techniques",
                "organic farming methods",
                "crop disease management",
                "fertilizer application guide",
                "irrigation system setup",
                "pest control strategies",
                "soil health testing",
                "weather monitoring tools",
                "market price analysis"
        };

        for (String suggestion : commonSuggestions) {
            if (suggestion.toLowerCase().contains(query.toLowerCase())) {
                suggestions.add(suggestion);
            }
        }

        return suggestions.stream().limit(5).collect(Collectors.toList());
    }

    private String generateQueryCorrection(String query) {
        // Simple spell correction logic
        Map<String, String> corrections = new HashMap<>();
        corrections.put("fertlizer", "fertilizer");
        corrections.put("irrigaton", "irrigation");
        corrections.put("pestcide", "pesticide");
        corrections.put("harvestng", "harvesting");
        corrections.put("cultivaton", "cultivation");

        for (Map.Entry<String, String> correction : corrections.entrySet()) {
            if (query.contains(correction.getKey())) {
                return query.replace(correction.getKey(), correction.getValue());
            }
        }

        return null;
    }

    private List<SearchSuggestionResponse> getPollSuggestions(String query) {
        List<Poll> polls = pollRepository.findByTitleContainingIgnoreCaseAndIsPublicTrue(query,
                org.springframework.data.domain.PageRequest.of(0, 5));

        return polls.stream().map(poll -> {
            SearchSuggestionResponse suggestion = new SearchSuggestionResponse();
            suggestion.setText(poll.getTitle());
            suggestion.setType("poll");
            suggestion.setCount(poll.getTotalVotes());
            suggestion.setScore(poll.getTotalVotes().doubleValue());
            suggestion.setCategory(poll.getCategory());
            return suggestion;
        }).collect(Collectors.toList());
    }

    private List<SearchSuggestionResponse> getCropSuggestions(String query) {
        List<Crop> crops = cropRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(query,
                org.springframework.data.domain.PageRequest.of(0, 5));

        return crops.stream().map(crop -> {
            SearchSuggestionResponse suggestion = new SearchSuggestionResponse();
            suggestion.setText(crop.getName());
            suggestion.setType("crop");
            suggestion.setCount((long) crop.getPopularityScore());
            suggestion.setScore(crop.getPopularityScore().doubleValue());
            suggestion.setCategory(crop.getCategory().name());
            return suggestion;
        }).collect(Collectors.toList());
    }

    private List<SearchSuggestionResponse> getUserSuggestions(String query) {
        List<User> users = userRepository.findByFullNameContainingIgnoreCaseAndIsActiveTrue(query,
                org.springframework.data.domain.PageRequest.of(0, 3));

        return users.stream().map(user -> {
            SearchSuggestionResponse suggestion = new SearchSuggestionResponse();
            suggestion.setText(user.getFullName());
            suggestion.setType("user");
            suggestion.setCount(1L);
            suggestion.setScore(1.0);
            suggestion.setCategory(user.getRole().name());
            return suggestion;
        }).collect(Collectors.toList());
    }

    private List<SearchSuggestionResponse> getPopularSearchSuggestions(String query) {
        List<String> popularSearches = getPopularSearches(10);

        return popularSearches.stream()
                .filter(search -> search.toLowerCase().contains(query.toLowerCase()))
                .map(search -> {
                    SearchSuggestionResponse suggestion = new SearchSuggestionResponse();
                    suggestion.setText(search);
                    suggestion.setType("popular");
                    suggestion.setCount(100L);
                    suggestion.setScore(100.0);
                    return suggestion;
                }).collect(Collectors.toList());
    }

    private List<String> getEntityNameCompletions(String query, String entityType, int limit) {
        List<String> completions = new ArrayList<>();

        switch (entityType) {
            case "polls":
                List<Poll> polls = pollRepository.findByTitleContainingIgnoreCaseAndIsPublicTrue(query,
                        org.springframework.data.domain.PageRequest.of(0, limit));
                completions.addAll(polls.stream().map(Poll::getTitle).collect(Collectors.toList()));
                break;
            case "crops":
                List<Crop> crops = cropRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(query,
                        org.springframework.data.domain.PageRequest.of(0, limit));
                completions.addAll(crops.stream().map(Crop::getName).collect(Collectors.toList()));
                break;
            case "users":
                List<User> users = userRepository.findByFullNameContainingIgnoreCaseAndIsActiveTrue(query,
                        org.springframework.data.domain.PageRequest.of(0, limit));
                completions.addAll(users.stream().map(User::getFullName).collect(Collectors.toList()));
                break;
        }

        return completions;
    }

    private List<String> getPopularSearchCompletions(String query, int limit) {
        return getPopularSearches(limit).stream()
                .filter(search -> search.toLowerCase().startsWith(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    private void updateSearchAnalytics(String query) {
        // In a real implementation, this would update search analytics in database
        // For now, we'll just track popular terms in cache
        String cacheKey = "search_term_count_" + query.toLowerCase();
        Integer currentCount = cacheService.get(cacheKey, Integer.class);
        if (currentCount == null) {
            currentCount = 0;
        }
        cacheService.put(cacheKey, currentCount + 1, 86400); // Cache for 24 hours
    }
}
