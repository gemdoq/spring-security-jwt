package com.example.jwt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 로그인 요청 DTO입니다.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {

    /**
     * 이메일 (로그인 ID)
     */
    @NotBlank(message = "이메일은 필수 입력값입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    /**
     * 비밀번호
     */
    @NotBlank(message = "비밀번호는 필수 입력값입니다.")
    private String password;

    /**
     * 로그인 상태 유지 여부 (Remember Me)
     *
     * - true: Refresh Token 유효기간 30일
     * - false: Refresh Token 유효기간 7일
     *
     * JWT는 Stateless이므로 전통적인 세션 기반 Remember Me를 사용할 수 없습니다.
     * 대신 Refresh Token의 수명을 조절하여 동일한 효과를 냅니다.
     *
     * 왜 Access Token이 아닌 Refresh Token의 수명을 조절할까요?
     * - Access Token은 탈취 시 피해를 최소화하기 위해 짧게 유지합니다 (1시간)
     * - Refresh Token의 수명을 늘려서 "로그인 유지" 효과를 냅니다
     * - 30일 동안 Refresh Token이 유효하면, 사용자는 30일간 자동 로그인됩니다
     */
    private boolean rememberMe;
}
