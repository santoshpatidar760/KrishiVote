package com.farmerpoll.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.regex.Pattern;

@Component
public class StringUtil {

    private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String NUMERIC = "0123456789";
    private static final String ALPHABETIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Check if string is null or empty
     */
    public boolean isEmpty(String str) {
        return str == null || str.isEmpty();
    }

    /**
     * Check if string is null, empty or whitespace
     */
    public boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Check if string is not null and not empty
     */
    public boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * Check if string is not null, not empty and not whitespace
     */
    public boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    /**
     * Get default value if string is null or empty
     */
    public String defaultIfEmpty(String str, String defaultValue) {
        return isEmpty(str) ? defaultValue : str;
    }

    /**
     * Get default value if string is null, empty or whitespace
     */
    public String defaultIfBlank(String str, String defaultValue) {
        return isBlank(str) ? defaultValue : str;
    }

    /**
     * Capitalize first letter
     */
    public String capitalize(String str) {
        if (isEmpty(str)) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    /**
     * Capitalize first letter of each word
     */
    public String capitalizeWords(String str) {
        if (isEmpty(str)) return str;

        String[] words = str.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            if (i > 0) result.append(" ");
            result.append(capitalize(words[i]));
        }

        return result.toString();
    }

    /**
     * Convert to camelCase
     */
    public String toCamelCase(String str) {
        if (isEmpty(str)) return str;

        String[] words = str.split("[\\s_-]+");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            if (i == 0) {
                result.append(words[i].toLowerCase());
            } else {
                result.append(capitalize(words[i]));
            }
        }

        return result.toString();
    }

    /**
     * Convert to snake_case
     */
    public String toSnakeCase(String str) {
        if (isEmpty(str)) return str;

        return str.replaceAll("([a-z])([A-Z])", "$1_$2")
                .replaceAll("[\\s-]+", "_")
                .toLowerCase();
    }

    /**
     * Convert to kebab-case
     */
    public String toKebabCase(String str) {
        if (isEmpty(str)) return str;

        return str.replaceAll("([a-z])([A-Z])", "$1-$2")
                .replaceAll("[\\s_]+", "-")
                .toLowerCase();
    }

    /**
     * Generate random string
     */
    public String generateRandomString(int length) {
        return generateRandomString(length, ALPHANUMERIC);
    }

    /**
     * Generate random string with custom characters
     */
    public String generateRandomString(int length, String characters) {
        if (length <= 0) return "";

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < length; i++) {
            result.append(characters.charAt(RANDOM.nextInt(characters.length())));
        }

        return result.toString();
    }

    /**
     * Generate random numeric string
     */
    public String generateRandomNumeric(int length) {
        return generateRandomString(length, NUMERIC);
    }

    /**
     * Generate random alphabetic string
     */
    public String generateRandomAlphabetic(int length) {
        return generateRandomString(length, ALPHABETIC);
    }

    /**
     * Truncate string to max length
     */
    public String truncate(String str, int maxLength) {
        if (isEmpty(str) || str.length() <= maxLength) return str;
        return str.substring(0, maxLength);
    }

    /**
     * Truncate string with suffix
     */
    public String truncateWithSuffix(String str, int maxLength, String suffix) {
        if (isEmpty(str) || str.length() <= maxLength) return str;

        int truncateLength = maxLength - (suffix != null ? suffix.length() : 0);
        if (truncateLength <= 0) return suffix != null ? suffix : "";

        return str.substring(0, truncateLength) + (suffix != null ? suffix : "");
    }

    /**
     * Remove extra whitespace
     */
    public String normalizeWhitespace(String str) {
        if (isEmpty(str)) return str;
        return str.replaceAll("\\s+", " ").trim();
    }

    /**
     * Remove all whitespace
     */
    public String removeWhitespace(String str) {
        if (isEmpty(str)) return str;
        return str.replaceAll("\\s", "");
    }

    /**
     * Remove special characters
     */
    public String removeSpecialCharacters(String str) {
        if (isEmpty(str)) return str;
        return str.replaceAll("[^a-zA-Z0-9\\s]", "");
    }

    /**
     * Remove accents and diacritics
     */
    public String removeAccents(String str) {
        if (isEmpty(str)) return str;

        String normalized = Normalizer.normalize(str, Normalizer.Form.NFD);
        return Pattern.compile("\\p{InCombiningDiacriticalMarks}+").matcher(normalized).replaceAll("");
    }

    /**
     * Create slug from string
     */
    public String createSlug(String str) {
        if (isEmpty(str)) return str;

        return removeAccents(str)
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    /**
     * Mask string (e.g., email, phone)
     */
    public String maskString(String str, int visibleStart, int visibleEnd, char maskChar) {
        if (isEmpty(str) || str.length() <= visibleStart + visibleEnd) return str;

        StringBuilder masked = new StringBuilder();

        // Add visible start
        masked.append(str.substring(0, visibleStart));

        // Add mask characters
        int maskLength = str.length() - visibleStart - visibleEnd;
        for (int i = 0; i < maskLength; i++) {
            masked.append(maskChar);
        }

        // Add visible end
        masked.append(str.substring(str.length() - visibleEnd));

        return masked.toString();
    }

    /**
     * Mask email
     */
    public String maskEmail(String email) {
        if (isEmpty(email) || !email.contains("@")) return email;

        String[] parts = email.split("@");
        if (parts.length != 2) return email;

        String username = parts[0];
        String domain = parts[1];

        String maskedUsername = username.length() > 2 ?
                username.charAt(0) + "***" + username.charAt(username.length() - 1) :
                username;

        return maskedUsername + "@" + domain;
    }

    /**
     * Mask phone number
     */
    public String maskPhoneNumber(String phone) {
        if (isEmpty(phone)) return phone;

        String digitsOnly = phone.replaceAll("\\D", "");
        if (digitsOnly.length() < 4) return phone;

        return maskString(digitsOnly, 2, 2, '*');
    }

    /**
     * Extract numbers from string
     */
    public String extractNumbers(String str) {
        if (isEmpty(str)) return "";
        return str.replaceAll("\\D", "");
    }

    /**
     * Extract letters from string
     */
    public String extractLetters(String str) {
        if (isEmpty(str)) return "";
        return str.replaceAll("[^a-zA-Z]", "");
    }

    /**
     * Count words in string
     */
    public int countWords(String str) {
        if (isBlank(str)) return 0;
        return str.trim().split("\\s+").length;
    }

    /**
     * Count characters excluding whitespace
     */
    public int countCharacters(String str) {
        if (isEmpty(str)) return 0;
        return removeWhitespace(str).length();
    }

    /**
     * Reverse string
     */
    public String reverse(String str) {
        if (isEmpty(str)) return str;
        return new StringBuilder(str).reverse().toString();
    }

    /**
     * Check if string is palindrome
     */
    public boolean isPalindrome(String str) {
        if (isEmpty(str)) return false;

        String cleaned = removeWhitespace(str).toLowerCase();
        return cleaned.equals(reverse(cleaned));
    }

    /**
     * Join strings with delimiter
     */
    public String join(List<String> strings, String delimiter) {
        if (strings == null || strings.isEmpty()) return "";

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < strings.size(); i++) {
            if (i > 0) result.append(delimiter);
            result.append(strings.get(i));
        }

        return result.toString();
    }

    /**
     * Split string and trim parts
     */
    public List<String> splitAndTrim(String str, String delimiter) {
        if (isEmpty(str)) return new ArrayList<>();

        return Arrays.stream(str.split(delimiter))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Escape HTML characters
     */
    public String escapeHtml(String str) {
        if (isEmpty(str)) return str;

        return str.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * Unescape HTML characters
     */
    public String unescapeHtml(String str) {
        if (isEmpty(str)) return str;

        return str.replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
    }

    /**
     * Get similarity between two strings (0.0 to 1.0)
     */
    public double getSimilarity(String str1, String str2) {
        if (str1 == null && str2 == null) return 1.0;
        if (str1 == null || str2 == null) return 0.0;
        if (str1.equals(str2)) return 1.0;

        int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0) return 1.0;

        return (maxLength - getLevenshteinDistance(str1, str2)) / (double) maxLength;
    }

    /**
     * Calculate Levenshtein distance between two strings
     */
    public int getLevenshteinDistance(String str1, String str2) {
        if (str1 == null) str1 = "";
        if (str2 == null) str2 = "";

        int len1 = str1.length();
        int len2 = str2.length();

        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = str1.charAt(i - 1) == str2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }

        return dp[len1][len2];
    }
}
