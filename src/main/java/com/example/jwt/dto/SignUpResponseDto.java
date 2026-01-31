package com.example.jwt.dto;

import com.example.jwt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 회원가입 응답 DTO입니다.
 *
 * 회원가입 성공 시 생성된 회원 정보를 반환합니다.
 * 비밀번호는 절대 응답에 포함하지 않습니다!
 */
@Getter
@AllArgsConstructor
public class SignUpResponseDto {

    /**
     * 생성된 회원 ID
     */
    private Long id;

    /**
     * 이메일
     */
    private String email;

    /**
     * 회원 이름
     */
    private String name;

    /**
     * Entity를 DTO로 변환하는 정적 팩토리 메서드
     *
     * 정적 팩토리 메서드란?
     * - 객체 생성을 담당하는 static 메서드입니다
     * - 생성자 대신 사용하면 가독성이 좋아집니다
     *
     * 예: SignUpResponseDto.from(user) → "User로부터 DTO를 만든다" 라고 읽힘
     *
     * @param user 변환할 UserEntity
     * @return 생성된 SignUpResponseDto
     */
    public static SignUpResponseDto from(UserEntity user) {
        return new SignUpResponseDto(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }
}
