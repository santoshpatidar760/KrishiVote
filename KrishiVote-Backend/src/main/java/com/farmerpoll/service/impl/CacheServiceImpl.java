package com.farmerpoll.service.impl;

import com.farmerpoll.service.interfaces.CacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class CacheServiceImpl implements CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private ObjectMapper objectMapper;

    @Value("${cache.provider:redis}")
    private String cacheProvider;

    @Value("${cache.default-ttl:3600}")
    private int defaultTtlSeconds;

    @Value("${cache.key-prefix:farmerpoll}")
    private String keyPrefix;

    @Value("${cache.enable-statistics:true}")
    private boolean enableStatistics;

    // In-memory fallback cache
    private final Map<String, CacheEntry> inMemoryCache = new ConcurrentHashMap<>();

    // Cache statistics
    private final Map<String, CacheStats> cacheStatistics = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Start cleanup task for in-memory cache
        if ("memory".equalsIgnoreCase(cacheProvider)) {
            startCleanupTask();
        }
    }

    @Override
    public void put(String key, Object value, int ttlSeconds) {
        if (!StringUtils.hasText(key) || value == null) {
            return;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                putRedis(fullKey, value, ttlSeconds);
            } else {
                putMemory(fullKey, value, ttlSeconds);
            }

            updateStatistics(key, "PUT");

        } catch (Exception e) {
            // Fallback to in-memory cache if Redis fails
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                putMemory(fullKey, value, ttlSeconds);
            }
        }
    }

    @Override
    public void put(String key, Object value) {
        put(key, value, defaultTtlSeconds);
    }

    @Override
    public <T> T get(String key, Class<T> type) {
        if (!StringUtils.hasText(key)) {
            return null;
        }

        String fullKey = buildKey(key);

        try {
            T result;
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                result = getRedis(fullKey, type);
            } else {
                result = getMemory(fullKey, type);
            }

            if (result != null) {
                updateStatistics(key, "HIT");
                return result;
            } else {
                updateStatistics(key, "MISS");
                return null;
            }

        } catch (Exception e) {
            // Fallback to in-memory cache if Redis fails
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                T result = getMemory(fullKey, type);
                if (result != null) {
                    updateStatistics(key, "HIT");
                    return result;
                } else {
                    updateStatistics(key, "MISS");
                    return null;
                }
            }
            updateStatistics(key, "ERROR");
            return null;
        }
    }

    @Override
    public String getString(String key) {
        return get(key, String.class);
    }

    @Override
    public Integer getInteger(String key) {
        return get(key, Integer.class);
    }

    @Override
    public Long getLong(String key) {
        return get(key, Long.class);
    }

    @Override
    public Boolean getBoolean(String key) {
        return get(key, Boolean.class);
    }

    @Override
    public <T> List<T> getList(String key, Class<T> elementType) {
        if (!StringUtils.hasText(key)) {
            return null;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Object cached = redisTemplate.opsForValue().get(fullKey);
                if (cached != null) {
                    updateStatistics(key, "HIT");
                    if (cached instanceof List) {
                        return (List<T>) cached;
                    } else if (cached instanceof String) {
                        TypeReference<List<T>> typeRef = new TypeReference<List<T>>() {};
                        return objectMapper.readValue((String) cached, typeRef);
                    }
                }
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                if (entry != null && !entry.isExpired()) {
                    updateStatistics(key, "HIT");
                    return (List<T>) entry.getValue();
                }
            }

            updateStatistics(key, "MISS");
            return null;

        } catch (Exception e) {
            updateStatistics(key, "ERROR");
            return null;
        }
    }

    @Override
    public <K, V> Map<K, V> getMap(String key, Class<K> keyType, Class<V> valueType) {
        if (!StringUtils.hasText(key)) {
            return null;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Object cached = redisTemplate.opsForValue().get(fullKey);
                if (cached != null) {
                    updateStatistics(key, "HIT");
                    if (cached instanceof Map) {
                        return (Map<K, V>) cached;
                    } else if (cached instanceof String) {
                        TypeReference<Map<K, V>> typeRef = new TypeReference<Map<K, V>>() {};
                        return objectMapper.readValue((String) cached, typeRef);
                    }
                }
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                if (entry != null && !entry.isExpired()) {
                    updateStatistics(key, "HIT");
                    return (Map<K, V>) entry.getValue();
                }
            }

            updateStatistics(key, "MISS");
            return null;

        } catch (Exception e) {
            updateStatistics(key, "ERROR");
            return null;
        }
    }

    @Override
    public boolean exists(String key) {
        if (!StringUtils.hasText(key)) {
            return false;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                return Boolean.TRUE.equals(redisTemplate.hasKey(fullKey));
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                return entry != null && !entry.isExpired();
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void evict(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                redisTemplate.delete(fullKey);
            } else {
                inMemoryCache.remove(fullKey);
            }

            updateStatistics(key, "EVICT");

        } catch (Exception e) {
            // Fallback to in-memory eviction
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                inMemoryCache.remove(fullKey);
            }
        }
    }

    @Override
    public void evictByPattern(String pattern) {
        if (!StringUtils.hasText(pattern)) {
            return;
        }

        String fullPattern = buildKey(pattern);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Set<String> keysToDelete = stringRedisTemplate.keys(fullPattern);
                if (keysToDelete != null && !keysToDelete.isEmpty()) {
                    redisTemplate.delete(keysToDelete);
                }
            } else {
                // For in-memory cache, convert pattern to regex
                String regex = fullPattern.replace("*", ".*");
                Set<String> keysToRemove = inMemoryCache.keySet().stream()
                        .filter(key -> key.matches(regex))
                        .collect(Collectors.toSet());
                keysToRemove.forEach(inMemoryCache::remove);
            }

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void clear() {
        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Set<String> keys = stringRedisTemplate.keys(keyPrefix + ":*");
                if (keys != null && !keys.isEmpty()) {
                    redisTemplate.delete(keys);
                }
            } else {
                inMemoryCache.clear();
            }

            // Clear statistics
            cacheStatistics.clear();

        } catch (Exception e) {
            // Fallback to clearing in-memory cache
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                inMemoryCache.clear();
            }
        }
    }

    @Override
    public Set<String> getKeys(String pattern) {
        if (!StringUtils.hasText(pattern)) {
            return Collections.emptySet();
        }

        String fullPattern = buildKey(pattern);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Set<String> keys = stringRedisTemplate.keys(fullPattern);
                return keys != null ? keys.stream()
                        .map(this::removeKeyPrefix)
                        .collect(Collectors.toSet()) : Collections.emptySet();
            } else {
                String regex = fullPattern.replace("*", ".*");
                return inMemoryCache.keySet().stream()
                        .filter(key -> key.matches(regex))
                        .map(this::removeKeyPrefix)
                        .collect(Collectors.toSet());
            }
        } catch (Exception e) {
            return Collections.emptySet();
        }
    }

    @Override
    public long getSize() {
        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Set<String> keys = stringRedisTemplate.keys(keyPrefix + ":*");
                return keys != null ? keys.size() : 0;
            } else {
                return inMemoryCache.size();
            }
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public void setExpire(String key, int ttlSeconds) {
        if (!StringUtils.hasText(key)) {
            return;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                redisTemplate.expire(fullKey, Duration.ofSeconds(ttlSeconds));
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                if (entry != null) {
                    entry.setExpiryTime(LocalDateTime.now().plusSeconds(ttlSeconds));
                }
            }
        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public long getTimeToLive(String key) {
        if (!StringUtils.hasText(key)) {
            return -2;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Long ttl = redisTemplate.getExpire(fullKey, TimeUnit.SECONDS);
                return ttl != null ? ttl : -2;
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                if (entry != null) {
                    if (entry.getExpiryTime() == null) {
                        return -1; // No expiry
                    }
                    long secondsUntilExpiry = Duration.between(LocalDateTime.now(), entry.getExpiryTime()).getSeconds();
                    return secondsUntilExpiry > 0 ? secondsUntilExpiry : 0;
                }
                return -2; // Key doesn't exist
            }
        } catch (Exception e) {
            return -2;
        }
    }

    @Override
    public void increment(String key) {
        increment(key, 1);
    }

    @Override
    public void increment(String key, long delta) {
        if (!StringUtils.hasText(key)) {
            return;
        }

        String fullKey = buildKey(key);

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                redisTemplate.opsForValue().increment(fullKey, delta);
            } else {
                CacheEntry entry = inMemoryCache.get(fullKey);
                if (entry != null && entry.getValue() instanceof Number && !entry.isExpired()) {
                    long currentValue = ((Number) entry.getValue()).longValue();
                    entry.setValue(currentValue + delta);
                } else {
                    inMemoryCache.put(fullKey, new CacheEntry(delta, null));
                }
            }
        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void decrement(String key) {
        decrement(key, 1);
    }

    @Override
    public void decrement(String key, long delta) {
        increment(key, -delta);
    }

    @Override
    public Object getCacheStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Overall statistics
        stats.put("cacheProvider", cacheProvider);
        stats.put("totalKeys", getSize());
        stats.put("statisticsEnabled", enableStatistics);

        if (enableStatistics && !cacheStatistics.isEmpty()) {
            // Hit/miss ratios
            long totalHits = cacheStatistics.values().stream()
                    .mapToLong(CacheStats::getHits)
                    .sum();
            long totalMisses = cacheStatistics.values().stream()
                    .mapToLong(CacheStats::getMisses)
                    .sum();
            long totalRequests = totalHits + totalMisses;

            stats.put("totalHits", totalHits);
            stats.put("totalMisses", totalMisses);
            stats.put("totalRequests", totalRequests);

            if (totalRequests > 0) {
                stats.put("hitRate", (double) totalHits / totalRequests * 100);
                stats.put("missRate", (double) totalMisses / totalRequests * 100);
            }

            // Top accessed keys
            List<Map<String, Object>> topKeys = cacheStatistics.entrySet().stream()
                    .sorted((e1, e2) -> Long.compare(e2.getValue().getTotalAccess(), e1.getValue().getTotalAccess()))
                    .limit(10)
                    .map(entry -> {
                        Map<String, Object> keyStats = new HashMap<>();
                        keyStats.put("key", entry.getKey());
                        keyStats.put("hits", entry.getValue().getHits());
                        keyStats.put("misses", entry.getValue().getMisses());
                        keyStats.put("totalAccess", entry.getValue().getTotalAccess());
                        keyStats.put("lastAccessed", entry.getValue().getLastAccessed());
                        return keyStats;
                    })
                    .collect(Collectors.toList());
            stats.put("topAccessedKeys", topKeys);
        }

        // Provider-specific statistics
        if ("redis".equalsIgnoreCase(cacheProvider)) {
            try {
                // Add Redis-specific stats if available
                stats.put("redisConnected", redisTemplate.getConnectionFactory() != null);
            } catch (Exception e) {
                stats.put("redisConnected", false);
            }
        } else {
            // In-memory cache statistics
            Map<String, Object> memoryStats = new HashMap<>();
            memoryStats.put("entriesCount", inMemoryCache.size());

            long expiredEntries = inMemoryCache.values().stream()
                    .filter(CacheEntry::isExpired)
                    .count();
            memoryStats.put("expiredEntries", expiredEntries);

            stats.put("memoryCache", memoryStats);
        }

        stats.put("lastUpdated", LocalDateTime.now());

        return stats;
    }

    @Override
    public void clearStatistics() {
        cacheStatistics.clear();
    }

    @Override
    public boolean isHealthy() {
        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                // Test Redis connection
                String testKey = buildKey("health_check");
                redisTemplate.opsForValue().set(testKey, "test", Duration.ofSeconds(5));
                String value = (String) redisTemplate.opsForValue().get(testKey);
                redisTemplate.delete(testKey);
                return "test".equals(value);
            } else {
                // In-memory cache is always healthy if we can access it
                return inMemoryCache != null;
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void warmup() {
        try {
            // Perform cache warming operations
            // This could include pre-loading frequently accessed data

            // Example: Pre-load some common cache keys
            Map<String, Object> commonData = new HashMap<>();
            commonData.put("system_status", "operational");
            commonData.put("cache_warmed_at", LocalDateTime.now());

            put("system_cache_warmup", commonData, 3600);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public Object exportCacheData() {
        Map<String, Object> export = new HashMap<>();
        export.put("provider", cacheProvider);
        export.put("exportTime", LocalDateTime.now());
        export.put("totalKeys", getSize());

        Map<String, Object> cacheData = new HashMap<>();

        try {
            if ("redis".equalsIgnoreCase(cacheProvider)) {
                Set<String> keys = stringRedisTemplate.keys(keyPrefix + ":*");
                if (keys != null) {
                    for (String key : keys) {
                        try {
                            Object value = redisTemplate.opsForValue().get(key);
                            String cleanKey = removeKeyPrefix(key);
                            cacheData.put(cleanKey, value);
                        } catch (Exception e) {
                            // Skip this key if there's an error
                        }
                    }
                }
            } else {
                for (Map.Entry<String, CacheEntry> entry : inMemoryCache.entrySet()) {
                    if (!entry.getValue().isExpired()) {
                        String cleanKey = removeKeyPrefix(entry.getKey());
                        cacheData.put(cleanKey, entry.getValue().getValue());
                    }
                }
            }
        } catch (Exception e) {
            export.put("error", "Failed to export cache data: " + e.getMessage());
        }

        export.put("data", cacheData);
        return export;
    }

    @Override
    public void importCacheData(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            return;
        }

        try {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                put(entry.getKey(), entry.getValue(), defaultTtlSeconds);
            }
        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    // Private helper methods
    private String buildKey(String key) {
        return keyPrefix + ":" + key;
    }

    private String removeKeyPrefix(String fullKey) {
        String prefix = keyPrefix + ":";
        return fullKey.startsWith(prefix) ? fullKey.substring(prefix.length()) : fullKey;
    }

    private void putRedis(String key, Object value, int ttlSeconds) {
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(ttlSeconds));
        } else {
            // Serialize complex objects to JSON
            try {
                String jsonValue = objectMapper.writeValueAsString(value);
                redisTemplate.opsForValue().set(key, jsonValue, Duration.ofSeconds(ttlSeconds));
            } catch (Exception e) {
                // Fall back to direct storage
                redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(ttlSeconds));
            }
        }
    }

    private void putMemory(String key, Object value, int ttlSeconds) {
        LocalDateTime expiryTime = ttlSeconds > 0 ? LocalDateTime.now().plusSeconds(ttlSeconds) : null;
        inMemoryCache.put(key, new CacheEntry(value, expiryTime));
    }

    private <T> T getRedis(String key, Class<T> type) {
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached == null) {
            return null;
        }

        if (type.isAssignableFrom(cached.getClass())) {
            return type.cast(cached);
        }

        // Try to deserialize from JSON
        if (cached instanceof String) {
            try {
                return objectMapper.readValue((String) cached, type);
            } catch (Exception e) {
                // If deserialization fails, try direct cast
                if (type.isAssignableFrom(cached.getClass())) {
                    return type.cast(cached);
                }
            }
        }

        return null;
    }

    private <T> T getMemory(String key, Class<T> type) {
        CacheEntry entry = inMemoryCache.get(key);
        if (entry == null || entry.isExpired()) {
            if (entry != null && entry.isExpired()) {
                inMemoryCache.remove(key); // Clean up expired entry
            }
            return null;
        }

        Object value = entry.getValue();
        if (value != null && type.isAssignableFrom(value.getClass())) {
            return type.cast(value);
        }

        return null;
    }

    private void updateStatistics(String key, String operation) {
        if (!enableStatistics) {
            return;
        }

        CacheStats stats = cacheStatistics.computeIfAbsent(key, k -> new CacheStats());
        stats.setLastAccessed(LocalDateTime.now());

        switch (operation.toLowerCase()) {
            case "hit":
                stats.incrementHits();
                break;
            case "miss":
                stats.incrementMisses();
                break;
            case "put":
                stats.incrementPuts();
                break;
            case "evict":
                stats.incrementEvictions();
                break;
            case "error":
                stats.incrementErrors();
                break;
        }
    }

    private void startCleanupTask() {
        // Run cleanup every 5 minutes
        Timer cleanupTimer = new Timer("cache-cleanup", true);
        cleanupTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                cleanupExpiredEntries();
            }
        }, 5 * 60 * 1000, 5 * 60 * 1000); // 5 minutes
    }

    private void cleanupExpiredEntries() {
        try {
            inMemoryCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    // Inner classes
    private static class CacheEntry {
        private Object value;
        private LocalDateTime expiryTime;

        public CacheEntry(Object value, LocalDateTime expiryTime) {
            this.value = value;
            this.expiryTime = expiryTime;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }

        public void setExpiryTime(LocalDateTime expiryTime) {
            this.expiryTime = expiryTime;
        }

        public boolean isExpired() {
            return expiryTime != null && LocalDateTime.now().isAfter(expiryTime);
        }
    }

    private static class CacheStats {
        private long hits = 0;
        private long misses = 0;
        private long puts = 0;
        private long evictions = 0;
        private long errors = 0;
        private LocalDateTime lastAccessed;

        public void incrementHits() {
            hits++;
        }

        public void incrementMisses() {
            misses++;
        }

        public void incrementPuts() {
            puts++;
        }

        public void incrementEvictions() {
            evictions++;
        }

        public void incrementErrors() {
            errors++;
        }

        public long getHits() {
            return hits;
        }

        public long getMisses() {
            return misses;
        }

        public long getPuts() {
            return puts;
        }

        public long getEvictions() {
            return evictions;
        }

        public long getErrors() {
            return errors;
        }

        public long getTotalAccess() {
            return hits + misses;
        }

        public LocalDateTime getLastAccessed() {
            return lastAccessed;
        }

        public void setLastAccessed(LocalDateTime lastAccessed) {
            this.lastAccessed = lastAccessed;
        }
    }
}
