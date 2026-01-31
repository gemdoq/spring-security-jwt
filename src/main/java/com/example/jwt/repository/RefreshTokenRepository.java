package com.example.jwt.repository;

import com.example.jwt.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Refresh Token을 데이터베이스에서 조회/저장하는 Repository입니다.
 *
 * Refresh Token 관련 주요 기능:
 * - 토큰 문자열로 조회 (토큰 검증 시)
 * - 특정 사용자의 모든 토큰 삭제 (전체 로그아웃 시)
 * - 특정 토큰 삭제 (단일 기기 로그아웃 시)
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {

    /**
     * 토큰 문자열로 Refresh Token을 조회합니다.
     *
     * 토큰 리프레쉬 요청이 왔을 때:
     * 1. 클라이언트가 보낸 Refresh Token 문자열로 DB 조회
     * 2. 존재하면 해당 토큰 정보를 반환
     * 3. 존재하지 않으면 Optional.empty() 반환 (토큰이 유효하지 않음)
     *
     * @param token Refresh Token 문자열
     * @return 해당 토큰 엔티티 (없으면 Optional.empty())
     */
    Optional<RefreshTokenEntity> findByToken(String token);

    /**
     * 특정 사용자의 모든 Refresh Token을 삭제합니다.
     *
     * 사용 상황:
     * - 비밀번호 변경 시: 모든 기기에서 로그아웃 처리
     * - 계정 보안 이슈 시: 모든 세션 종료
     * - 회원 탈퇴 시: 모든 토큰 정리
     *
     * Spring Data JPA의 삭제 메서드:
     * deleteBy + 필드명 → 해당 조건의 모든 레코드 삭제
     *
     * @param userId 삭제할 사용자의 ID
     */
    void deleteByUserId(Long userId);

    /**
     * 토큰 문자열로 Refresh Token을 삭제합니다.
     *
     * 사용 상황:
     * - 단일 기기 로그아웃: 현재 사용 중인 토큰만 삭제
     * - 토큰 갱신 후 기존 토큰 삭제
     *
     * @param token 삭제할 Refresh Token 문자열
     */
    void deleteByToken(String token);
}
