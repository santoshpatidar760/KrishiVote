package com.farmerpoll.util;

import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@Component
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9]{10,15}$"
    );

    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._-]{3,20}$"
    );

    private static final Pattern AADHAR_PATTERN = Pattern.compile(
            "^[2-9]{1}[0-9]{3}\\s[0-9]{4}\\s[0-9]{4}$|^[2-9]{1}[0-9]{11}$"
    );

    private static final Pattern PINCODE_PATTERN = Pattern.compile(
            "^[1-9][0-9]{5}$"
    );

    private final Validator validator;

    public ValidationUtil(Validator validator) {
        this.validator = validator;
    }

    /**
     * Validate email format
     */
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate phone number format
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        return phoneNumber != null && PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Validate username format
     */
    public boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Validate Aadhar number format
     */
    public boolean isValidAadharNumber(String aadharNumber) {
        return aadharNumber != null && AADHAR_PATTERN.matcher(aadharNumber).matches();
    }

    /**
     * Validate pincode format
     */
    public boolean isValidPincode(String pincode) {
        return pincode != null && PINCODE_PATTERN.matcher(pincode).matches();
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUppercase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLowercase = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecialChar = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);

        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }

    /**
     * Get password strength score (0-4)
     */
    public int getPasswordStrength(String password) {
        if (password == null) return 0;

        int score = 0;

        if (password.length() >= 8) score++;
        if (password.chars().anyMatch(Character::isUpperCase)) score++;
        if (password.chars().anyMatch(Character::isLowerCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0)) score++;

        return Math.min(score, 4);
    }

    /**
     * Validate string is not null or empty
     */
    public boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validate string length
     */
    public boolean isValidLength(String value, int minLength, int maxLength) {
        if (value == null) return false;
        int length = value.length();
        return length >= minLength && length <= maxLength;
    }

    /**
     * Validate numeric range
     */
    public boolean isInRange(Number value, Number min, Number max) {
        if (value == null) return false;
        double val = value.doubleValue();
        double minVal = min.doubleValue();
        double maxVal = max.doubleValue();
        return val >= minVal && val <= maxVal;
    }

    /**
     * Validate object using Bean Validation annotations
     */
    public <T> ValidationResult validateObject(T object) {
        Set<ConstraintViolation<T>> violations = validator.validate(object);

        ValidationResult result = new ValidationResult();
        result.setValid(violations.isEmpty());

        if (!violations.isEmpty()) {
            Map<String, String> errors = new HashMap<>();
            for (ConstraintViolation<T> violation : violations) {
                errors.put(violation.getPropertyPath().toString(), violation.getMessage());
            }
            result.setErrors(errors);
        }

        return result;
    }

    /**
     * Validate list of objects
     */
    public <T> List<ValidationResult> validateObjects(List<T> objects) {
        List<ValidationResult> results = new ArrayList<>();
        for (T object : objects) {
            results.add(validateObject(object));
        }
        return results;
    }

    /**
     * Validate file extension
     */
    public boolean isValidFileExtension(String filename, List<String> allowedExtensions) {
        if (filename == null || allowedExtensions == null) return false;

        String extension = getFileExtension(filename).toLowerCase();
        return allowedExtensions.contains(extension);
    }

    /**
     * Get file extension from filename
     */
    public String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * Validate file size
     */
    public boolean isValidFileSize(long fileSize, long maxSize) {
        return fileSize > 0 && fileSize <= maxSize;
    }

    /**
     * Validate URL format
     */
    public boolean isValidUrl(String url) {
        if (url == null) return false;
        try {
            new java.net.URL(url);
            return true;
        } catch (java.net.MalformedURLException e) {
            return false;
        }
    }

    /**
     * Validate date range
     */
    public boolean isValidDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
        return startDate != null && endDate != null && startDate.isBefore(endDate);
    }

    /**
     * Sanitize string input
     */
    public String sanitizeInput(String input) {
        if (input == null) return null;

        return input.trim()
                .replaceAll("<script[^>]*>.*?</script>", "")
                .replaceAll("<[^>]+>", "")
                .replaceAll("[<>\"'&]", "");
    }

    /**
     * Validate JSON format
     */
    public boolean isValidJson(String json) {
        if (json == null) return false;
        try {
            new com.fasterxml.jackson.databind.ObjectMapper().readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * ValidationResult inner class
     */
    public static class ValidationResult {
        private boolean valid;
        private Map<String, String> errors = new HashMap<>();
        private List<String> warnings = new ArrayList<>();

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public Map<String, String> getErrors() { return errors; }
        public void setErrors(Map<String, String> errors) { this.errors = errors; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }

        public void addError(String field, String message) {
            this.errors.put(field, message);
            this.valid = false;
        }

        public void addWarning(String message) {
            this.warnings.add(message);
        }
    }
}
