package com.example.jwt.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원 정보를 저장하는 엔티티 클래스입니다.
 *
 * JPA 엔티티란?
 * - 데이터베이스 테이블과 1:1로 매핑되는 자바 클래스입니다
 * - 이 클래스의 필드들이 테이블의 컬럼이 됩니다
 * - JPA가 자동으로 SQL을 생성해서 DB와 연동합니다
 */
@Entity                              // JPA 엔티티임을 선언
@Table(name = "users")               // 테이블 이름을 "users"로 지정 (user는 예약어일 수 있음)
@Getter                              // 모든 필드의 Getter 메서드 자동 생성
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // 기본 생성자 (JPA 필수, 외부 사용 제한)
public class UserEntity {

    /**
     * 회원 고유 ID (Primary Key)
     * - @GeneratedValue: DB가 자동으로 ID를 생성 (1, 2, 3, ...)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 이메일 주소 (로그인 ID로 사용)
     * - unique = true: 중복된 이메일 불가
     * - nullable = false: 필수 입력
     */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * 비밀번호 (암호화되어 저장됨)
     * - BCrypt로 암호화된 비밀번호가 저장됩니다
     * - 원본 비밀번호는 절대 저장하지 않습니다
     */
    @Column(nullable = false)
    private String password;

    /**
     * 회원 이름
     */
    @Column(nullable = false, length = 50)
    private String name;

    /**
     * 회원 권한 (ROLE_USER, ROLE_ADMIN)
     *
     * @Enumerated(EnumType.STRING): Enum을 문자열로 저장
     * - ORDINAL(기본값)은 0, 1, 2... 숫자로 저장하는데,
     *   Enum 순서가 바뀌면 문제가 생기므로 STRING을 권장합니다
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * 회원 권한을 정의하는 Enum
     *
     * Spring Security에서 권한은 "ROLE_" 접두사로 시작해야 합니다
     * - ROLE_USER: 일반 사용자
     * - ROLE_ADMIN: 관리자
     */
    public enum Role {
        ROLE_USER,
        ROLE_ADMIN
    }

    /**
     * 빌더 패턴으로 객체 생성
     *
     * 빌더 패턴을 사용하면 어떤 값이 어떤 필드에 들어가는지 명확하게 알 수 있습니다:
     * UserEntity user = UserEntity.builder()
     *     .email("test@example.com")
     *     .password("encodedPassword")
     *     .name("홍길동")
     *     .role(Role.ROLE_USER)
     *     .build();
     */
    @Builder
    public UserEntity(String email, String password, String name, Role role) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = role;
    }
}
