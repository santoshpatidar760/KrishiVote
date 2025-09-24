package com.farmerpoll.util;

public final class Constants {

    // Security Constants
    public static final String JWT_SECRET_DEFAULT = "mySecretKeyForFarmerPollApplication2025";
    public static final long JWT_EXPIRATION_MS = 86400000L; // 24 hours
    public static final long REFRESH_TOKEN_EXPIRATION_MS = 604800000L; // 7 days
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";

    // File Upload Constants
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String UPLOAD_DIR = "uploads/";
    public static final String[] ALLOWED_FILE_EXTENSIONS = {
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt", "csv", "xlsx"
    };

    // Pagination Constants
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIR = "desc";

    // Cache Keys
    public static final String CACHE_USER_PREFIX = "user:";
    public static final String CACHE_POLL_PREFIX = "poll:";
    public static final String CACHE_CROP_PREFIX = "crop:";
    public static final String CACHE_SEARCH_PREFIX = "search:";

    // Email Templates
    public static final String EMAIL_TEMPLATE_WELCOME = "welcome-email";
    public static final String EMAIL_TEMPLATE_VERIFICATION = "verification-email";
    public static final String EMAIL_TEMPLATE_PASSWORD_RESET = "password-reset-email";
    public static final String EMAIL_TEMPLATE_POLL_NOTIFICATION = "poll-notification-email";

    // Application Messages
    public static final String SUCCESS_MESSAGE = "Operation completed successfully";
    public static final String ERROR_MESSAGE = "An error occurred";
    public static final String UNAUTHORIZED_MESSAGE = "Unauthorized access";
    public static final String FORBIDDEN_MESSAGE = "Access denied";
    public static final String NOT_FOUND_MESSAGE = "Resource not found";

    // Validation Messages
    public static final String VALIDATION_REQUIRED = "This field is required";
    public static final String VALIDATION_EMAIL_INVALID = "Please provide a valid email address";
    public static final String VALIDATION_PASSWORD_WEAK = "Password must be at least 8 characters long";
    public static final String VALIDATION_FILE_TOO_LARGE = "File size exceeds maximum allowed limit";

    // Private constructor to prevent instantiation
    private Constants() {}
}
