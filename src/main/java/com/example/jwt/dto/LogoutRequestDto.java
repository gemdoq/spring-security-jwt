package com.example.jwt.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 로그아웃 요청 DTO입니다.
 *
 * 로그아웃 시 Refresh Token을 서버에서 삭제하여 무효화합니다.
 *
 * JWT 로그아웃의 특징:
 * - Access Token은 서버에서 무효화할 수 없습니다 (Stateless)
 * - 따라서 Refresh Token만 삭제합니다
 * - Access Token은 만료될 때까지 유효하지만, 보통 짧은 시간이라 큰 문제 없습니다
 * - 더 엄격한 보안이 필요하면 Access Token 블랙리스트를 Redis에 저장하기도 합니다
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LogoutRequestDto {

    /**
     * Refresh Token
     *
     * - 이 토큰을 DB에서 삭제하여 무효화합니다
     * - 이후 이 토큰으로 Access Token 갱신을 시도하면 실패합니다
     */
    @NotBlank(message = "Refresh Token은 필수입니다.")
    private String refreshToken;
}
