package com.farmerpoll.util;

import com.farmerpoll.dto.response.common.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
public class PaginationUtil {

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_FIELD = "createdAt";
    public static final String DEFAULT_SORT_DIRECTION = "desc";

    /**
     * Create Pageable with default values
     */
    public Pageable createPageable(Integer page, Integer size) {
        return createPageable(page, size, DEFAULT_SORT_FIELD, DEFAULT_SORT_DIRECTION);
    }

    /**
     * Create Pageable with sorting
     */
    public Pageable createPageable(Integer page, Integer size, String sortField, String sortDirection) {
        // Set defaults
        int pageNumber = page != null ? Math.max(0, page) : 0;
        int pageSize = size != null ? Math.min(Math.max(1, size), MAX_PAGE_SIZE) : DEFAULT_PAGE_SIZE;
        String field = sortField != null ? sortField : DEFAULT_SORT_FIELD;
        String direction = sortDirection != null ? sortDirection : DEFAULT_SORT_DIRECTION;

        // Create sort
        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(field).descending() :
                Sort.by(field).ascending();

        return PageRequest.of(pageNumber, pageSize, sort);
    }

    /**
     * Create Pageable with multiple sort fields
     */
    public Pageable createPageable(Integer page, Integer size, Map<String, String> sortFields) {
        int pageNumber = page != null ? Math.max(0, page) : 0;
        int pageSize = size != null ? Math.min(Math.max(1, size), MAX_PAGE_SIZE) : DEFAULT_PAGE_SIZE;

        if (sortFields == null || sortFields.isEmpty()) {
            return PageRequest.of(pageNumber, pageSize);
        }

        Sort sort = null;
        for (Map.Entry<String, String> entry : sortFields.entrySet()) {
            String field = entry.getKey();
            String direction = entry.getValue();

            Sort fieldSort = direction.equalsIgnoreCase("desc") ?
                    Sort.by(field).descending() :
                    Sort.by(field).ascending();

            sort = sort == null ? fieldSort : sort.and(fieldSort);
        }

        return PageRequest.of(pageNumber, pageSize, sort != null ? sort : Sort.unsorted());
    }

    /**
     * Create PagedResponse from Spring Data Page
     */
    public <T> PagedResponse<T> createPagedResponse(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    /**
     * Create PagedResponse from list and pagination info
     */
    public <T> PagedResponse<T> createPagedResponse(List<T> content, int page, int size,
                                                    long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean isFirst = page == 0;
        boolean isLast = page >= totalPages - 1;

        return new PagedResponse<>(
                content,
                page,
                size,
                totalElements,
                totalPages,
                isFirst,
                isLast
        );
    }

    /**
     * Get pagination metadata
     */
    public Map<String, Object> getPaginationMetadata(Page<?> page) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("page", page.getNumber());
        metadata.put("size", page.getSize());
        metadata.put("totalElements", page.getTotalElements());
        metadata.put("totalPages", page.getTotalPages());
        metadata.put("first", page.isFirst());
        metadata.put("last", page.isLast());
        metadata.put("numberOfElements", page.getNumberOfElements());
        metadata.put("empty", page.isEmpty());
        metadata.put("hasContent", page.hasContent());
        metadata.put("hasNext", page.hasNext());
        metadata.put("hasPrevious", page.hasPrevious());

        if (page.hasNext()) {
            metadata.put("nextPage", page.getNumber() + 1);
        }
        if (page.hasPrevious()) {
            metadata.put("previousPage", page.getNumber() - 1);
        }

        return metadata;
    }

    /**
     * Validate pagination parameters
     */
    public PaginationValidationResult validatePaginationParams(Integer page, Integer size) {
        PaginationValidationResult result = new PaginationValidationResult();
        result.setValid(true);

        if (page != null && page < 0) {
            result.setValid(false);
            result.addError("page", "Page number cannot be negative");
        }

        if (size != null) {
            if (size < 1) {
                result.setValid(false);
                result.addError("size", "Page size must be at least 1");
            } else if (size > MAX_PAGE_SIZE) {
                result.setValid(false);
                result.addError("size", "Page size cannot exceed " + MAX_PAGE_SIZE);
            }
        }

        return result;
    }

    /**
     * Calculate offset from page and size
     */
    public long calculateOffset(int page, int size) {
        return (long) page * size;
    }

    /**
     * Calculate page number from offset and size
     */
    public int calculatePageFromOffset(long offset, int size) {
        return (int) (offset / size);
    }

    /**
     * Generate page numbers for pagination UI
     */
    public List<Integer> generatePageNumbers(int currentPage, int totalPages, int maxVisiblePages) {
        List<Integer> pageNumbers = new java.util.ArrayList<>();

        if (totalPages <= maxVisiblePages) {
            // Show all pages
            for (int i = 0; i < totalPages; i++) {
                pageNumbers.add(i);
            }
        } else {
            // Calculate start and end pages
            int startPage = Math.max(0, currentPage - maxVisiblePages / 2);
            int endPage = Math.min(totalPages - 1, startPage + maxVisiblePages - 1);

            // Adjust start page if end page is at the limit
            if (endPage - startPage < maxVisiblePages - 1) {
                startPage = Math.max(0, endPage - maxVisiblePages + 1);
            }

            for (int i = startPage; i <= endPage; i++) {
                pageNumbers.add(i);
            }
        }

        return pageNumbers;
    }

    /**
     * Check if pagination is needed
     */
    public boolean isPaginationNeeded(long totalElements, int pageSize) {
        return totalElements > pageSize;
    }

    /**
     * Get pagination summary text
     */
    public String getPaginationSummary(Page<?> page) {
        if (page.isEmpty()) {
            return "No results found";
        }

        long startItem = page.getNumber() * page.getSize() + 1;
        long endItem = Math.min(startItem + page.getNumberOfElements() - 1, page.getTotalElements());

        return String.format("Showing %d to %d of %d results",
                startItem, endItem, page.getTotalElements());
    }

    /**
     * Create navigation links
     */
    public Map<String, String> createNavigationLinks(Page<?> page, String baseUrl) {
        Map<String, String> links = new HashMap<>();

        // Self link
        links.put("self", String.format("%s?page=%d&size=%d", baseUrl, page.getNumber(), page.getSize()));

        // First page link
        links.put("first", String.format("%s?page=0&size=%d", baseUrl, page.getSize()));

        // Last page link
        links.put("last", String.format("%s?page=%d&size=%d", baseUrl, page.getTotalPages() - 1, page.getSize()));

        // Previous page link
        if (page.hasPrevious()) {
            links.put("prev", String.format("%s?page=%d&size=%d", baseUrl, page.getNumber() - 1, page.getSize()));
        }

        // Next page link
        if (page.hasNext()) {
            links.put("next", String.format("%s?page=%d&size=%d", baseUrl, page.getNumber() + 1, page.getSize()));
        }

        return links;
    }

    /**
     * PaginationValidationResult inner class
     */
    public static class PaginationValidationResult {
        private boolean valid;
        private Map<String, String> errors = new HashMap<>();

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public Map<String, String> getErrors() { return errors; }
        public void setErrors(Map<String, String> errors) { this.errors = errors; }

        public void addError(String field, String message) {
            this.errors.put(field, message);
            this.valid = false;
        }
    }
}
