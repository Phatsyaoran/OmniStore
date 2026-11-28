package com.omnistore.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CacheConfig {

    public static final String CACHE_STORE_CONFIG = "storeConfig";
    public static final String CACHE_CATEGORIES = "categories";
    public static final String CACHE_PRODUCTS = "products";
    public static final String CACHE_FACETS = "attributeFacets";

    @Bean
    public CacheManager cacheManager(@Value("${app.cache.ttl-minutes:10}") long ttlMinutes) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                CACHE_STORE_CONFIG,
                CACHE_CATEGORIES,
                CACHE_PRODUCTS,
                CACHE_FACETS
        );
        cacheManager.setCaffeine(
                Caffeine.newBuilder()
                        .expireAfterWrite(Duration.ofMinutes(ttlMinutes))
                        .maximumSize(500)
        );
        return cacheManager;
    }
}
