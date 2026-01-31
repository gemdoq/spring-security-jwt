package com.example.jwt.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Refresh Token을 저장하는 엔티티 클래스입니다.
 *
 * Refresh Token이란?
 * - Access Token이 만료되었을 때, 새로운 Access Token을 발급받기 위해 사용하는 토큰입니다
 * - Access Token보다 유효기간이 길어서(7일~30일), 사용자가 자주 로그인하지 않아도 됩니다
 *
 * 왜 DB에 저장할까요?
 * - Access Token은 서버에 저장하지 않습니다 (Stateless)
 * - 하지만 Refresh Token은 DB에 저장해서:
 *   1) 로그아웃 시 토큰을 무효화할 수 있습니다
 *   2) 토큰이 탈취되었을 때 삭제할 수 있습니다
 *   3) 여러 기기에서 로그인한 기록을 관리할 수 있습니다
 */
@Entity
@Table(name = "refresh_tokens", indexes = {
    // 토큰으로 조회할 때 빠르게 찾기 위한 인덱스
    @Index(name = "idx_refresh_token_token", columnList = "token"),
    // 사용자 ID로 조회할 때 빠르게 찾기 위한 인덱스
    @Index(name = "idx_refresh_token_user_id", columnList = "user_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshTokenEntity {

    /**
     * Refresh Token 고유 ID (Primary Key)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 이 토큰을 발급받은 사용자
     *
     * @ManyToOne: 여러 개의 Refresh Token이 하나의 User에 연결될 수 있음
     * - 한 사용자가 여러 기기(PC, 폰, 태블릿)에서 로그인하면 각각 Refresh Token이 생성됩니다
     *
     * FetchType.LAZY: 필요할 때만 User 정보를 조회 (성능 최적화)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    /**
     * Refresh Token 문자열
     * - 실제 JWT 토큰 값이 저장됩니다
     * - 토큰 길이가 길 수 있어서 500자로 설정
     */
    @Column(nullable = false, length = 500)
    private String token;

    /**
     * 토큰 만료 시간
     * - 이 시간이 지나면 토큰을 사용할 수 없습니다
     * - 로그인 시 rememberMe 옵션에 따라 7일 또는 30일로 설정됩니다
     */
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    /**
     * 빌더 패턴으로 객체 생성
     */
    @Builder
    public RefreshTokenEntity(UserEntity user, String token, LocalDateTime expiresAt) {
        this.user = user;
        this.token = token;
        this.expiresAt = expiresAt;
    }

    /**
     * 토큰이 만료되었는지 확인합니다
     *
     * @return true면 만료됨, false면 아직 유효함
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }

    /**
     * 토큰을 새로운 값으로 갱신합니다
     * - 토큰 재발급 시 사용됩니다
     *
     * @param newToken 새로운 토큰 문자열
     * @param newExpiresAt 새로운 만료 시간
     */
    public void updateToken(String newToken, LocalDateTime newExpiresAt) {
        this.token = newToken;
        this.expiresAt = newExpiresAt;
    }
}
