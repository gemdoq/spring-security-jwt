package com.example.jwt.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 토큰 리프레쉬 요청 DTO입니다.
 *
 * Access Token이 만료되었을 때, Refresh Token으로 새 Access Token을 발급받습니다.
 *
 * 토큰 리프레쉬 흐름:
 * 1. 클라이언트가 API 요청 → 401 (Access Token 만료)
 * 2. 클라이언트가 저장해둔 Refresh Token으로 /api/auth/token/refresh 호출
 * 3. 서버가 Refresh Token 검증 후 새 Access Token 발급
 * 4. 클라이언트가 새 Access Token으로 원래 API 재요청
 *
 * 이 과정이 보통 자동으로 이루어지므로 사용자는 모릅니다.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshRequestDto {

    /**
     * Refresh Token
     *
     * - 로그인 시 받은 Refresh Token을 보냅니다
     * - 서버에서 유효성을 검증한 후 새 Access Token을 발급합니다
     */
    @NotBlank(message = "Refresh Token은 필수입니다.")
    private String refreshToken;
}
