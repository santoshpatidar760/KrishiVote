//package com.farmerpoll.config;
//
//import com.fasterxml.jackson.annotation.JsonAutoDetect;
//import com.fasterxml.jackson.annotation.PropertyAccessor;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.type.CollectionType;
//import com.fasterxml.jackson.databind.type.MapType;
//import com.fasterxml.jackson.databind.type.TypeFactory;
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//import org.springframework.cache.CacheManager;
//import org.springframework.cache.annotation.EnableCaching;
//import org.springframework.data.redis.cache.RedisCacheManager;
//import org.springframework.data.redis.cache.RedisCacheConfiguration;
//
//import java.time.Duration;
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//@EnableCaching
//@ConditionalOnProperty(name = "spring.redis.enabled", havingValue = "true", matchIfMissing = true)
//public class RedisConfig {
//
//    @Value("${spring.redis.host:localhost}")
//    private String redisHost;
//
//    @Value("${spring.redis.port:6379}")
//    private int redisPort;
//
//    @Value("${spring.redis.password:}")
//    private String redisPassword;
//
//    @Value("${spring.redis.database:0}")
//    private int redisDatabase;
//
//    @Value("${spring.redis.timeout:5000}")
//    private int redisTimeout;
//
//    @Bean
//    public RedisConnectionFactory redisConnectionFactory() {
//        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
//        config.setHostName(redisHost);
//        config.setPort(redisPort);
//        config.setDatabase(redisDatabase);
//
//        if (redisPassword != null && !redisPassword.isEmpty()) {
//            config.setPassword(redisPassword);
//        }
//
//        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
//        factory.setValidateConnection(true);
//
//        return factory;
//    }
//
//    @Bean
//    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
//        RedisTemplate<String, Object> template = new RedisTemplate<>();
//        template.setConnectionFactory(connectionFactory);
//
//        // JSON serializer
//        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer =
//                new Jackson2JsonRedisSerializer<>(Object.class);
//
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
//        objectMapper.registerModule(new JavaTimeModule());
//        objectMapper.activateDefaultTyping(objectMapper.getPolymorphicTypeValidator(),
//                ObjectMapper.DefaultTyping.NON_FINAL);
//
//        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);
//
//        // String serializer
//        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
//
//        // Set serializers
//        template.setKeySerializer(stringRedisSerializer);
//        template.setHashKeySerializer(stringRedisSerializer);
//        template.setValueSerializer(jackson2JsonRedisSerializer);
//        template.setHashValueSerializer(jackson2JsonRedisSerializer);
//        template.setDefaultSerializer(jackson2JsonRedisSerializer);
//
//        template.afterPropertiesSet();
//        return template;
//    }
//
//    @Bean
//    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
//        StringRedisTemplate template = new StringRedisTemplate();
//        template.setConnectionFactory(connectionFactory);
//        return template;
//    }
//
//    @Bean
//    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
//        // Default cache configuration
//        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
//                .entryTtl(Duration.ofHours(1))
//                .serializeKeysWith(org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
//                        .fromSerializer(new StringRedisSerializer()))
//                .serializeValuesWith(org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair
//                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
//                .disableCachingNullValues();
//
//        // Specific cache configurations
//        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
//
//        // User cache - 30 minutes
//        cacheConfigurations.put("users",
//                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(30)));
//
//        // Poll cache - 15 minutes
//        cacheConfigurations.put("polls",
//                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(15)));
//
//        // Search cache - 10 minutes
//        cacheConfigurations.put("search",
//                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(10)));
//
//        // Analytics cache - 5 minutes
//        cacheConfigurations.put("analytics",
//                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofMinutes(5)));
//
//        // Long-term cache - 24 hours
//        cacheConfigurations.put("longterm",
//                RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofHours(24)));
//
//        return RedisCacheManager.builder(connectionFactory)
//                .cacheDefaults(defaultConfig)
//                .withInitialCacheConfigurations(cacheConfigurations)
//                .build();
//    }
//
//    // Custom Redis template for specific data types
//    @Bean
//    public RedisTemplate<String, String> stringStringRedisTemplate(RedisConnectionFactory connectionFactory) {
//        RedisTemplate<String, String> template = new RedisTemplate<>();
//        template.setConnectionFactory(connectionFactory);
//        template.setDefaultSerializer(new StringRedisSerializer());
//        return template;
//    }
//
//    // Template for storing lists
//    @Bean
//    public RedisTemplate<String, java.util.List<Object>> listRedisTemplate(RedisConnectionFactory connectionFactory) {
//        RedisTemplate<String, java.util.List<Object>> template = new RedisTemplate<>();
//        template.setConnectionFactory(connectionFactory);
//
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.registerModule(new JavaTimeModule());
//
//        Jackson2JsonRedisSerializer<java.util.List<Object>> serializer = new Jackson2JsonRedisSerializer<>(
//                objectMapper.getTypeFactory().constructCollectionType(java.util.List.class, Object.class));
//        serializer.setObjectMapper(objectMapper);
//
//        template.setKeySerializer(new StringRedisSerializer());
//        template.setValueSerializer(serializer);
//
//        return template;
//    }
//
//    // Template for storing maps
//    @Bean
//    public RedisTemplate<String, Map<String, Object>> mapRedisTemplate(RedisConnectionFactory connectionFactory) {
//        RedisTemplate<String, Map<String, Object>> template = new RedisTemplate<>();
//        template.setConnectionFactory(connectionFactory);
//
//        ObjectMapper objectMapper = new ObjectMapper();
//        objectMapper.registerModule(new JavaTimeModule());
//
//        Jackson2JsonRedisSerializer<Map<String, Object>> serializer = new Jackson2JsonRedisSerializer<>(
//                objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
//        serializer.setObjectMapper(objectMapper);
//
//        template.setKeySerializer(new StringRedisSerializer());
//        template.setValueSerializer(serializer);
//
//        return template;
//    }
//}
