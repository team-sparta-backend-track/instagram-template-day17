package com.example.instagramclone.core.config;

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

/**
 * Spring Cache + Redis 설정.
 *
 * <p><b>왜 이 클래스가 필요한가?</b><br>
 * {@code spring-boot-starter-data-redis}가 classpath에 있고 {@code @EnableCaching}이 붙어 있으면
 * Spring Boot가 {@link RedisCacheManager}를 자동 구성해 준다.
 * 단, 기본값은 TTL=무한 · 직렬화=JDK 바이트스트림 이다.
 * <ul>
 *   <li>TTL을 주지 않으면 캐시 데이터가 Redis에 영원히 남아 "썩은 데이터" 문제를 유발한다.</li>
 *   <li>JDK 직렬화는 {@link java.io.Serializable} 구현 강제 + 가독성 없음 → Jackson JSON 직렬화로 대체한다.</li>
 * </ul>
 * 따라서 커스텀 {@link RedisCacheManager} 빈을 직접 등록한다.</p>
 *
 * <p><b>직렬화 전략</b><br>
 * 키: {@link StringRedisSerializer} — redis-cli 에서 문자열로 바로 읽힌다.<br>
 * 값: {@link GenericJackson2JsonRedisSerializer} — JSON 형태로 저장, Record/POJO 모두 지원.</p>
 *
 * <pre>
 * redis-cli 에서 확인 예시:
 *   KEYS *                 → "profileStats::42:user1" 처럼 사람이 읽을 수 있는 키가 보인다.
 *   GET "profileStats::42:user1"  → JSON 형태의 MemberProfileResponse 가 보인다.
 * </pre>
 */
@Configuration
@EnableCaching   // Spring Cache 추상화 활성화 — @Cacheable / @CacheEvict 등 AOP 프록시가 작동하기 시작한다.
public class CacheConfig {

    // ================================================================
    // TODO [Day 17 Live - Step 4 시작 전] RedisCacheManager 커스텀
    //
    // ================================================================

    /**
     * 커스텀 {@link RedisCacheManager} 빈.
     *
     * <p><b>라이브 구현 포인트</b>
     * <ol>
     *   <li>기본 TTL 설정 (defaultCacheConfig) — 모든 캐시에 공통 적용</li>
     *   <li>캐시별 개별 TTL 설정 (perCacheConfig) — 캐시마다 다른 만료 시간 부여</li>
     *   <li>Jackson 직렬화 적용 — redis-cli에서 JSON으로 읽히게 한다</li>
     * </ol>
     * </p>
     *
     * <p><b>self-invocation 함정 복습</b><br>
     * 이 빈이 아무리 잘 만들어져도, 같은 클래스 내부에서 {@code @Cacheable} 메서드를
     * 직접 호출하면 Spring AOP 프록시를 우회해 캐시가 전혀 동작하지 않는다.
     * → 별도 빈으로 분리하거나 self 주입으로 해결한다.</p>
     *
     * @param connectionFactory Spring Boot 자동 구성 RedisConnectionFactory (Lettuce)
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // TODO [Live] Step 1: 공통 기본 설정 (defaultCacheConfig) 작성
        //   - TTL: 5분 (Duration.ofMinutes(5))
        //   - 키 직렬화: StringRedisSerializer
        //   - 값 직렬화: GenericJackson2JsonRedisSerializer
        //   - null 캐싱: true (Cache Penetration 방어)
        //
        //   힌트:
        //   RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
        //       .entryTtl(Duration.ofMinutes(5))
        //       .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
        //       .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // TODO [Live] Step 2: 캐시별 개별 TTL 설정 (withInitialCacheConfigurations)
        //   - CacheNames.PROFILE_STATS → TTL 5분 (defaultConfig 그대로 또는 명시)
        //
        //   힌트:
        //   Map<String, RedisCacheConfiguration> perCacheConfig = Map.of(
        //       CacheNames.PROFILE_STATS, defaultConfig.entryTtl(Duration.ofMinutes(5))
        //   );

        // TODO [Live] Step 3: RedisCacheManager 빌드 & 반환
        //   힌트:
        //   return RedisCacheManager.builder(connectionFactory)
        //       .cacheDefaults(defaultConfig)
        //       .withInitialCacheConfigurations(perCacheConfig)
        //       .build();

        // (TTL 없음 + JDK 직렬화 → 수업 중 "왜 JSON이 아닌가?" 확인용)
        return RedisCacheManager.builder(connectionFactory).build();
    }

    // ================================================================
    // 완성 코드 (참고용 — 라이브 후 TODO를 이 코드로 교체하세요)
    // ================================================================
    /*
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {

        // 값 직렬화: Jackson JSON → redis-cli 에서 바로 읽히는 JSON 형태로 저장된다.
        // GenericJackson2JsonRedisSerializer 는 클래스 정보(@class)를 JSON 안에 포함해
        // 역직렬화 시 어떤 타입으로 복원할지 알 수 있다.
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();

        // 기본 캐시 설정 (모든 캐시에 공통 적용)
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                // TTL: 5분 — 시간이 지나면 Redis 가 자동으로 삭제한다.
                // TTL 을 주지 않으면 썩은 데이터가 Redis 에 영원히 남는다!
                .entryTtl(Duration.ofMinutes(5))
                // 키: 문자열 직렬화 → redis-cli 에서 "profileStats::42:user1" 처럼 보인다.
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                // 값: Jackson JSON 직렬화 → JDK 바이트스트림 대신 사람이 읽을 수 있는 JSON
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));
                // null 캐싱: 기본값 true → Cache Penetration 방어
                // 존재하지 않는 키로 반복 조회 시 매번 DB를 찌르는 것을 막는다.
                // 단, 실제 데이터가 생겼을 때 @CacheEvict 를 빠뜨리면 영원히 null 로 보이니 주의!
                // .disableCachingNullValues()  ← null 캐싱을 끄고 싶을 때만 추가

        // 캐시별 개별 TTL 설정 (선택 — 캐시마다 다른 만료 시간이 필요할 때)
        Map<String, RedisCacheConfiguration> perCacheConfig = Map.of(
                // 프로필 통계는 5분 TTL + 팔로우/게시물 변경 시 Evict 를 조합해 신선도를 유지한다.
                CacheNames.PROFILE_STATS, defaultConfig.entryTtl(Duration.ofMinutes(5))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(perCacheConfig)
                .build();
    }
    */
}
