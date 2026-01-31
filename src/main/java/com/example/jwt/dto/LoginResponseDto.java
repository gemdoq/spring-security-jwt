package com.example.jwt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * 로그인 응답 DTO입니다.
 *
 * 로그인 성공 시 Access Token과 Refresh Token을 반환합니다.
 */
@Getter
@Builder
@AllArgsConstructor
public class LoginResponseDto {

    /**
     * Access Token
     *
     * - API 요청 시 Authorization 헤더에 담아서 보냅니다
     * - 형식: "Bearer {accessToken}"
     * - 유효기간: 1시간
     */
    private String accessToken;

    /**
     * Refresh Token
     *
     * - Access Token이 만료되었을 때 새 토큰을 발급받는 데 사용합니다
     * - 유효기간: 7일 (rememberMe: false) 또는 30일 (rememberMe: true)
     * - 안전한 곳에 저장해야 합니다 (HttpOnly 쿠키 권장)
     */
    private String refreshToken;

    /**
     * Access Token 만료까지 남은 시간 (초)
     *
     * - 클라이언트에서 토큰 갱신 타이밍을 계산하는 데 사용할 수 있습니다
     * - 예: 만료 5분 전에 미리 갱신
     */
    private long expiresIn;

    /**
     * 토큰 타입
     *
     * - 항상 "Bearer"입니다
     * - OAuth 2.0 표준에 따른 것입니다
     */
    private String tokenType;
}
