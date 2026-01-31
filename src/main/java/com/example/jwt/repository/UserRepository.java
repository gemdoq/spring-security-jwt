package com.example.jwt.repository;

import com.example.jwt.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 회원 정보를 데이터베이스에서 조회/저장하는 Repository입니다.
 *
 * JpaRepository란?
 * - Spring Data JPA가 제공하는 인터페이스입니다
 * - 기본적인 CRUD(Create, Read, Update, Delete) 메서드를 자동으로 제공합니다
 * - 우리가 직접 SQL을 작성하지 않아도 됩니다!
 *
 * JpaRepository<엔티티클래스, ID타입>
 * - UserEntity: 다룰 엔티티
 * - Long: UserEntity의 ID 타입
 *
 * 자동으로 제공되는 메서드들:
 * - save(entity): 저장 또는 수정
 * - findById(id): ID로 조회
 * - findAll(): 전체 조회
 * - delete(entity): 삭제
 * - count(): 개수 조회
 * 등등...
 */
@Repository  // 이 인터페이스가 Repository임을 Spring에게 알려줍니다
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * 이메일로 회원을 조회합니다.
     *
     * Spring Data JPA의 "메서드 이름으로 쿼리 생성" 기능:
     * - findBy + 필드명 형태로 메서드를 선언하면
     * - Spring이 자동으로 해당 필드로 조회하는 SQL을 생성합니다
     *
     * findByEmail(email) → SELECT * FROM users WHERE email = ?
     *
     * Optional<T>란?
     * - 값이 있을 수도 있고 없을 수도 있음을 명시적으로 표현합니다
     * - null 체크를 강제하여 NullPointerException을 방지합니다
     * - 이메일로 조회했을 때 해당 회원이 없을 수 있으므로 Optional 사용
     *
     * @param email 조회할 이메일
     * @return 해당 이메일의 회원 (없으면 Optional.empty())
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * 해당 이메일이 이미 존재하는지 확인합니다.
     *
     * existsBy + 필드명 → 존재 여부를 boolean으로 반환
     * existsByEmail(email) → SELECT EXISTS(SELECT 1 FROM users WHERE email = ?)
     *
     * 회원가입 시 이메일 중복 체크에 사용합니다.
     *
     * @param email 확인할 이메일
     * @return true면 이미 존재함, false면 사용 가능
     */
    boolean existsByEmail(String email);
}
