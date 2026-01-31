package com.example.jwt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 토큰 리프레쉬 응답 DTO입니다.
 *
 * 새로 발급된 Access Token 정보를 반환합니다.
 * Refresh Token은 갱신하지 않습니다 (Rotation 정책에 따라 다름).
 */
@Getter
@Builder
@AllArgsConstructor
public class TokenRefreshResponseDto {

    /**
     * 새로 발급된 Access Token
     */
    private String accessToken;

    /**
     * Access Token 만료까지 남은 시간 (초)
     */
    private long expiresIn;

    /**
     * 토큰 타입 (항상 "Bearer")
     */
    private String tokenType;
}
