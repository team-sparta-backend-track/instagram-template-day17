package com.example.instagramclone.core.config;// src/main/java/com/example/instagramclone/core/config/CacheConfig.java

import com.example.instagramclone.core.constant.CacheNames;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

@Configuration
@EnableCaching  // ← Spring Cache 추상화 활성화
//   이 한 줄로 @Cacheable / @CacheEvict AOP 프록시가 작동 시작
public class CacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        // ① 값 직렬화 설정: Jackson JSON
        // GenericJackson2JsonRedisSerializer 는 JSON 안에 @class 타입 정보를 포함해서
        // 역직렬화 시 어떤 타입으로 복원할지 자동으로 안다.
        // redis-cli GET 하면 사람이 읽을 수 있는 JSON 이 보인다.
        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer();

        // ② 기본 캐시 설정 (모든 캐시에 적용)
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration
                .defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))          // TTL: 5분
                .serializeKeysWith(                        // 키: 문자열
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(                      // 값: JSON
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(jsonSerializer));
        // .disableCachingNullValues() ← null 캐싱을 끄고 싶을 때만 추가
        //                                기본값은 null도 캐싱 (Part 3에서 상세 설명)

        // ③ 캐시별 개별 TTL
        Map<String, RedisCacheConfiguration> perCacheConfig = Map.of(
                CacheNames.PROFILE_STATS,
                defaultConfig.entryTtl(Duration.ofMinutes(5))
        );

        // ④ RedisCacheManager 조립
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(perCacheConfig)
                .build();
    }
}