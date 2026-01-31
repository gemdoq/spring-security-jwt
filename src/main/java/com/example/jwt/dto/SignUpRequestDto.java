package com.example.jwt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원가입 요청 DTO입니다.
 *
 * DTO(Data Transfer Object)란?
 * - 계층 간 데이터 전달을 위한 객체입니다
 * - 컨트롤러와 클라이언트 사이에서 데이터를 주고받을 때 사용합니다
 * - Entity를 직접 노출하지 않고 DTO를 사용하는 이유:
 *   1. Entity의 모든 필드를 노출하지 않아도 됩니다 (필요한 것만 선택)
 *   2. 입력 검증 로직을 DTO에 모을 수 있습니다
 *   3. API 스펙과 DB 스키마를 분리할 수 있습니다
 *
 * 검증 어노테이션 (@NotBlank, @Email 등):
 * - spring-boot-starter-validation 의존성이 필요합니다
 * - 컨트롤러에서 @Valid와 함께 사용하면 자동으로 검증됩니다
 */
@Getter
@NoArgsConstructor   // 기본 생성자 (JSON 역직렬화에 필요)
@AllArgsConstructor  // 모든 필드를 받는 생성자
public class SignUpRequestDto {

    /**
     * 이메일 (로그인 ID로 사용)
     *
     * @NotBlank: null이 아니고, 빈 문자열이 아니고, 공백만 있는 것도 아니어야 함
     * @Email: 이메일 형식이어야 함 (xxx@xxx.xxx)
     */
    @NotBlank(message = "이메일은 필수 입력값입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    /**
     * 비밀번호
     *
     * @Size: 최소 4자, 최대 20자
     * - 실제 서비스에서는 더 복잡한 비밀번호 정책을 적용합니다
     *   (대소문자, 숫자, 특수문자 조합 등)
     * - 튜토리얼이므로 간단하게 설정합니다
     */
    @NotBlank(message = "비밀번호는 필수 입력값입니다.")
    @Size(min = 4, max = 20, message = "비밀번호는 4자 이상 20자 이하로 입력해주세요.")
    private String password;

    /**
     * 회원 이름
     */
    @NotBlank(message = "이름은 필수 입력값입니다.")
    @Size(max = 50, message = "이름은 50자 이하로 입력해주세요.")
    private String name;
}
