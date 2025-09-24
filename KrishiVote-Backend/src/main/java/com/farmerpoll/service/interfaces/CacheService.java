package com.farmerpoll.service.interfaces;

import java.time.Duration;
import java.util.Set;

public interface CacheService {

    void put(String key, Object value);
    void put(String key, Object value, Duration duration);
    <T> T get(String key, Class<T> type);
    boolean exists(String key);
    void delete(String key);
    void deletePattern(String pattern);
    void clear();
    Set<String> getKeys(String pattern);
    long getExpire(String key);
    void setExpire(String key, Duration duration);
    long increment(String key);
    long decrement(String key);
    long size();

    // Cache statistics
    long getHitCount();
    long getMissCount();
    double getHitRatio();
}
