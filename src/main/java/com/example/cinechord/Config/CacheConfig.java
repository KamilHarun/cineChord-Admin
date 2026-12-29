package com.example.cinechord.Config;

import com.example.cinechord.Dto.response.PublicBackstageItemDto;
import com.example.cinechord.Dto.response.PublicHomeSlideDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
@EnableCaching
@Slf4j
public class CacheConfig implements CachingConfigurer {
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10))
                .disableCachingNullValues()
                .prefixCacheNameWith("cinechord::")
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        ObjectMapper mapper = new ObjectMapper()
                .findAndRegisterModules()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        Map<String, RedisCacheConfiguration> perCache = Map.of(
                "about",            defaults.entryTtl(Duration.ofHours(1)),
                "works",            defaults.entryTtl(Duration.ofMinutes(30)),
                "services",         listCache(defaults, mapper, ServiceResponseDto.class, Duration.ofHours(1)),
                "backstage-public", listCache(defaults, mapper, PublicBackstageItemDto.class, Duration.ofMinutes(30)),
                "home-public",      listCache(defaults, mapper, PublicHomeSlideDto.class, Duration.ofMinutes(10))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withInitialCacheConfigurations(perCache)
                .enableStatistics()
                .build();
    }

    private RedisCacheConfiguration listCache(RedisCacheConfiguration base, ObjectMapper mapper,
                                              Class<?> itemType, Duration ttl) {
        JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, itemType);
        return base.entryTtl(ttl).serializeValuesWith(
                RedisSerializationContext.SerializationPair
                        .fromSerializer(new Jackson2JsonRedisSerializer<Object>(mapper, type)));
    }
    // Redis düşəndə sayt çökməsin
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                log.warn("Redis GET failed [{}::{}]: {}", cache.getName(), key, e.getMessage());
            }
            @Override
            public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                log.warn("Redis PUT failed [{}::{}]: {}", cache.getName(), key, e.getMessage());
            }
            @Override
            public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                log.warn("Redis EVICT failed [{}::{}]: {}", cache.getName(), key, e.getMessage());
            }
            @Override
            public void handleCacheClearError(RuntimeException e, Cache cache) {
                log.warn("Redis CLEAR failed [{}]: {}", cache.getName(), e.getMessage());
            }
        };
    }
}
