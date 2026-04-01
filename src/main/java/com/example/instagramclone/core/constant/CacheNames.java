package com.example.instagramclone.core.constant;

/**
 * Spring Cache 이름 상수 모음.
 *
 * <p>캐시 이름을 문자열 리터럴로 직접 쓰면 오타가 나도 컴파일 시점에 잡히지 않는다.
 * 이 클래스에 상수로 모아 두면 IDE 자동완성 + 오타 방지 + 전체 캐시 목록 파악이 한 곳에서 가능하다.</p>
 *
 * <p>네이밍 규칙: 도메인 + 용도 (camelCase)</p>
 *
 * <pre>
 * 사용 예:
 *   {@code @Cacheable(value = CacheNames.PROFILE_STATS, key = "#loginMemberId + ':' + #username")}
 *   {@code @CacheEvict(value = CacheNames.PROFILE_STATS, key = ...)}
 * </pre>
 */
public final class CacheNames {

    /**
     * 프로필 헤더 집계 캐시.
     * 팔로워 수 · 팔로잉 수 · 게시물 수 + isFollowing + isCurrentUser 를 담은
     * {@code MemberProfileResponse} 를 TTL 동안 보관한다.
     *
     * <p>무효화 시점:
     * <ul>
     *   <li>팔로우 / 언팔로우 발생 시 (FollowService)</li>
     *   <li>게시물 작성 / 삭제 시 (PostService)</li>
     * </ul>
     */
    public static final String PROFILE_STATS = "profileStats";

    private CacheNames() {
        // 유틸리티 클래스 — 인스턴스화 방지
    }
}
