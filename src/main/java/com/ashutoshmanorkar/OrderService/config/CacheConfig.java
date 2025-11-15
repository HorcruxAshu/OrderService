package com.ashutoshmanorkar.OrderService.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.*;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class CacheConfig {

    // If spring.redis.host property is present, create RedisConnectionFactory bean automatically
    @Bean
    @ConditionalOnProperty(name = "spring.redis.host")
    public RedisConnectionFactory redisConnectionFactory(
            @Value("${spring.redis.host}") String host,
            @Value("${spring.redis.port:6379}") int port) {
        return new LettuceConnectionFactory(host, port);
    }

    @Bean
    @ConditionalOnProperty(name = "spring.redis.host")
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory,
                                          @Value("${app.cache.ttl-seconds:120}") long ttlSeconds) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(ttlSeconds))
                .disableCachingNullValues();
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }

    // Fallback cache manager when Redis not configured
    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "spring.redis", name = "host", havingValue = "", matchIfMissing = true)
    public CacheManager inMemoryCacheManager(@Value("${app.cache.ttl-seconds:120}") long ttlSeconds) {
        // Using simple ConcurrentMap based caches (ttl won't be enforced automatically here).
        // We'll implement TTL logic at service layer or use a custom wrapper (simpler for demo).
        SimpleCacheManager manager = new SimpleCacheManager();
        List<Cache> caches = new ArrayList<>();
        // create a named cache for order-by-id
        caches.add(new ConcurrentMapCache("ordersById"));
        manager.setCaches(caches);
        return manager;
    }
}
