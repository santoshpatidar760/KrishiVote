package com.farmerpoll.util;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class SearchUtil {

    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9\\s]");

    /**
     * Clean search query
     */
    public String cleanSearchQuery(String query) {
        if (query == null) return "";

        return query.trim()
                .toLowerCase()
                .replaceAll("\\s+", " ")
                .replaceAll("[^a-zA-Z0-9\\s-_]", "");
    }

    /**
     * Extract search terms from query
     */
    public List<String> extractSearchTerms(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String cleanQuery = cleanSearchQuery(query);
        return Arrays.stream(cleanQuery.split("\\s+"))
                .filter(term -> term.length() > 1) // Filter out single characters
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Create search query for database (LIKE pattern)
     */
    public String createLikePattern(String searchTerm) {
        if (searchTerm == null) return "%%";
        return "%" + searchTerm.toLowerCase().replace("_", "\\_").replace("%", "\\%") + "%";
    }

    /**
     * Create full-text search query
     */
    public String createFullTextSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "";
        }

        List<String> terms = extractSearchTerms(query);
        if (terms.isEmpty()) {
            return "";
        }

        // Create boolean search query (for MySQL MATCH...AGAINST)
        return terms.stream()
                .map(term -> "+" + term + "*")
                .collect(Collectors.joining(" "));
    }

    /**
     * Highlight search terms in text
     */
    public String highlightSearchTerms(String text, String query, String highlightTag) {
        if (text == null || query == null || query.trim().isEmpty()) {
            return text;
        }

        List<String> terms = extractSearchTerms(query);
        String result = text;

        for (String term : terms) {
            String regex = "(?i)" + Pattern.quote(term);
            result = result.replaceAll(regex, "<" + highlightTag + ">$0</" + highlightTag + ">");
        }

        return result;
    }

    /**
     * Calculate search relevance score
     */
    public double calculateRelevanceScore(String text, String query) {
        if (text == null || query == null || query.trim().isEmpty()) {
            return 0.0;
        }

        String lowerText = text.toLowerCase();
        List<String> terms = extractSearchTerms(query);

        if (terms.isEmpty()) {
            return 0.0;
        }

        double score = 0.0;
        int totalTerms = terms.size();

        for (String term : terms) {
            String lowerTerm = term.toLowerCase();

            // Exact match in text
            if (lowerText.contains(lowerTerm)) {
                score += 1.0;

                // Bonus for exact phrase match
                if (lowerText.contains(query.toLowerCase())) {
                    score += 0.5;
                }

                // Bonus for match at beginning
                if (lowerText.startsWith(lowerTerm)) {
                    score += 0.3;
                }

                // Count occurrences
                int occurrences = countOccurrences(lowerText, lowerTerm);
                score += (occurrences - 1) * 0.1; // Additional points for multiple occurrences
            }
        }

        return score / totalTerms; // Normalize by number of terms
    }

    /**
     * Count occurrences of term in text
     */
    public int countOccurrences(String text, String term) {
        if (text == null || term == null || term.isEmpty()) {
            return 0;
        }

        int count = 0;
        int index = 0;
        String lowerText = text.toLowerCase();
        String lowerTerm = term.toLowerCase();

        while ((index = lowerText.indexOf(lowerTerm, index)) != -1) {
            count++;
            index += lowerTerm.length();
        }

        return count;
    }

    /**
     * Generate search suggestions
     */
    public List<String> generateSearchSuggestions(String query, List<String> dictionary) {
        if (query == null || query.trim().isEmpty() || dictionary == null) {
            return new ArrayList<>();
        }

        String cleanQuery = cleanSearchQuery(query);

        return dictionary.stream()
                .filter(item -> item.toLowerCase().contains(cleanQuery))
                .sorted((a, b) -> {
                    // Sort by relevance (starts with query first, then contains)
                    boolean aStarts = a.toLowerCase().startsWith(cleanQuery);
                    boolean bStarts = b.toLowerCase().startsWith(cleanQuery);

                    if (aStarts && !bStarts) return -1;
                    if (!aStarts && bStarts) return 1;

                    return a.compareToIgnoreCase(b);
                })
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Create autocomplete suggestions
     */
    public List<String> createAutocompleteSuggestions(String query, List<String> existingQueries) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String cleanQuery = cleanSearchQuery(query);

        return existingQueries.stream()
                .filter(existing -> existing.toLowerCase().startsWith(cleanQuery))
                .distinct()
                .sorted()
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * Parse search filters from query
     */
    public SearchFilters parseSearchFilters(String query) {
        SearchFilters filters = new SearchFilters();

        if (query == null || query.trim().isEmpty()) {
            return filters;
        }

        // Extract quoted phrases
        List<String> phrases = extractQuotedPhrases(query);
        filters.setPhrases(phrases);

        // Extract field-specific searches (e.g., title:keyword)
        Map<String, String> fieldSearches = extractFieldSearches(query);
        filters.setFieldSearches(fieldSearches);

        // Extract remaining terms
        String remainingQuery = removeFilteredTerms(query, phrases, fieldSearches);
        List<String> terms = extractSearchTerms(remainingQuery);
        filters.setTerms(terms);

        return filters;
    }

    /**
     * Extract quoted phrases from query
     */
    private List<String> extractQuotedPhrases(String query) {
        List<String> phrases = new ArrayList<>();
        Pattern pattern = Pattern.compile("\"([^\"]+)\"");
        java.util.regex.Matcher matcher = pattern.matcher(query);

        while (matcher.find()) {
            phrases.add(matcher.group(1));
        }

        return phrases;
    }

    /**
     * Extract field-specific searches
     */
    private Map<String, String> extractFieldSearches(String query) {
        Map<String, String> fieldSearches = new java.util.HashMap<>();
        Pattern pattern = Pattern.compile("(\\w+):(\\w+)");
        java.util.regex.Matcher matcher = pattern.matcher(query);

        while (matcher.find()) {
            fieldSearches.put(matcher.group(1), matcher.group(2));
        }

        return fieldSearches;
    }

    /**
     * Remove filtered terms from query
     */
    private String removeFilteredTerms(String query, List<String> phrases, Map<String, String> fieldSearches) {
        String result = query;

        // Remove quoted phrases
        for (String phrase : phrases) {
            result = result.replace("\"" + phrase + "\"", "");
        }

        // Remove field searches
        for (Map.Entry<String, String> entry : fieldSearches.entrySet()) {
            result = result.replace(entry.getKey() + ":" + entry.getValue(), "");
        }

        return result.trim();
    }

    /**
     * Create search summary
     */
    public String createSearchSummary(String query, long totalResults, long searchTime) {
        if (totalResults == 0) {
            return String.format("No results found for \"%s\"", query);
        }

        return String.format("Found %,d results for \"%s\" in %d ms",
                totalResults, query, searchTime);
    }

    /**
     * Validate search query
     */
    public SearchValidationResult validateSearchQuery(String query) {
        SearchValidationResult result = new SearchValidationResult();
        result.setValid(true);

        if (query == null) {
            result.setValid(false);
            result.setMessage("Search query cannot be null");
            return result;
        }

        String trimmedQuery = query.trim();

        if (trimmedQuery.isEmpty()) {
            result.setValid(false);
            result.setMessage("Search query cannot be empty");
            return result;
        }

        if (trimmedQuery.length() < 2) {
            result.setValid(false);
            result.setMessage("Search query must be at least 2 characters long");
            return result;
        }

        if (trimmedQuery.length() > 255) {
            result.setValid(false);
            result.setMessage("Search query cannot exceed 255 characters");
            return result;
        }

        // Check for suspicious patterns
        if (trimmedQuery.matches(".*[<>\"'%;()&+].*")) {
            result.setValid(false);
            result.setMessage("Search query contains invalid characters");
            return result;
        }

        result.setMessage("Valid search query");
        return result;
    }

    /**
     * SearchFilters inner class
     */
    public static class SearchFilters {
        private List<String> terms = new ArrayList<>();
        private List<String> phrases = new ArrayList<>();
        private Map<String, String> fieldSearches = new java.util.HashMap<>();

        // Getters and setters
        public List<String> getTerms() { return terms; }
        public void setTerms(List<String> terms) { this.terms = terms; }
        public List<String> getPhrases() { return phrases; }
        public void setPhrases(List<String> phrases) { this.phrases = phrases; }
        public Map<String, String> getFieldSearches() { return fieldSearches; }
        public void setFieldSearches(Map<String, String> fieldSearches) { this.fieldSearches = fieldSearches; }
    }

    /**
     * SearchValidationResult inner class
     */
    public static class SearchValidationResult {
        private boolean valid;
        private String message;

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
