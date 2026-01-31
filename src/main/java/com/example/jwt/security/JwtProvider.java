package com.example.jwt.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT(JSON Web Token) 토큰을 생성하고 검증하는 클래스입니다.
 *
 * JWT란?
 * - JSON 형태의 데이터를 안전하게 전송하기 위한 토큰입니다
 * - 토큰 자체에 사용자 정보(이메일, 권한 등)가 담겨 있습니다
 * - 서버에서 세션을 저장할 필요 없이 토큰만으로 사용자를 인증할 수 있습니다 (Stateless)
 *
 * JWT 구조: xxxxx.yyyyy.zzzzz
 * - Header: 토큰 타입(JWT)과 서명 알고리즘 정보
 * - Payload: 실제 데이터 (사용자 정보, 만료시간 등) - Claims라고 부릅니다
 * - Signature: 토큰이 위조되지 않았음을 검증하는 서명
 */
@Component  // Spring Bean으로 등록 (다른 클래스에서 주입받아 사용 가능)
public class JwtProvider {

    // 로그를 남기기 위한 Logger
    private static final Logger logger = LoggerFactory.getLogger(JwtProvider.class);

    // JWT 서명에 사용할 비밀키 (application.yml에서 주입)
    private final SecretKey secretKey;

    // Access Token 유효기간 (밀리초)
    private final long accessTokenExpiry;

    // Refresh Token 유효기간 - 짧은 버전 (밀리초) - rememberMe: false
    private final long refreshTokenShortExpiry;

    // Refresh Token 유효기간 - 긴 버전 (밀리초) - rememberMe: true
    private final long refreshTokenLongExpiry;

    /**
     * 생성자 - application.yml의 설정값을 주입받습니다
     *
     * @Value 어노테이션: application.yml의 값을 필드에 주입
     * ${jwt.secret} → application.yml의 jwt.secret 값을 가져옴
     */
    public JwtProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiry}") long accessTokenExpiry,
            @Value("${jwt.refresh-token-short-expiry}") long refreshTokenShortExpiry,
            @Value("${jwt.refresh-token-long-expiry}") long refreshTokenLongExpiry
    ) {
        // 문자열 비밀키를 SecretKey 객체로 변환
        // HMAC-SHA256 알고리즘을 사용합니다
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        // 초 단위를 밀리초로 변환 (1초 = 1000밀리초)
        this.accessTokenExpiry = accessTokenExpiry * 1000;
        this.refreshTokenShortExpiry = refreshTokenShortExpiry * 1000;
        this.refreshTokenLongExpiry = refreshTokenLongExpiry * 1000;
    }

    /**
     * Access Token을 생성합니다.
     *
     * Access Token이란?
     * - API 요청 시 사용자 인증에 사용되는 토큰입니다
     * - 유효기간이 짧습니다 (보통 1시간)
     * - 매 요청마다 Authorization 헤더에 담아서 보냅니다
     *
     * @param email 사용자 이메일 (토큰의 subject가 됨)
     * @param role 사용자 권한 (ROLE_USER, ROLE_ADMIN)
     * @return 생성된 Access Token 문자열
     */
    public String createAccessToken(String email, String role) {
        // 현재 시간
        Date now = new Date();
        // 만료 시간 = 현재 시간 + 유효기간
        Date expiry = new Date(now.getTime() + accessTokenExpiry);

        // Claims: 토큰에 담을 정보들
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);           // 사용자 권한
        claims.put("type", "access");       // 토큰 타입 (access/refresh 구분용)

        // JWT 토큰 생성
        return Jwts.builder()
                .claims(claims)              // 커스텀 클레임 추가
                .subject(email)              // 토큰 주체 (사용자 식별자)
                .issuedAt(now)               // 토큰 발급 시간
                .expiration(expiry)          // 토큰 만료 시간
                .signWith(secretKey)         // 비밀키로 서명
                .compact();                  // 토큰 문자열로 변환
    }

    /**
     * Refresh Token을 생성합니다.
     *
     * Refresh Token이란?
     * - Access Token을 갱신할 때 사용하는 토큰입니다
     * - 유효기간이 깁니다 (7일 ~ 30일)
     * - 로그인 상태를 유지하는 데 사용됩니다
     *
     * @param email 사용자 이메일
     * @param rememberMe 로그인 상태 유지 여부 (true: 30일, false: 7일)
     * @return 생성된 Refresh Token 문자열
     */
    public String createRefreshToken(String email, boolean rememberMe) {
        Date now = new Date();
        // rememberMe 여부에 따라 유효기간 결정
        long expiry = rememberMe ? refreshTokenLongExpiry : refreshTokenShortExpiry;
        Date expiryDate = new Date(now.getTime() + expiry);

        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");  // 토큰 타입

        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Refresh Token의 만료 시간을 계산합니다.
     * DB에 저장할 때 사용합니다.
     *
     * @param rememberMe 로그인 상태 유지 여부
     * @return 만료 시간 (밀리초)
     */
    public long getRefreshTokenExpiryMillis(boolean rememberMe) {
        return rememberMe ? refreshTokenLongExpiry : refreshTokenShortExpiry;
    }

    /**
     * 토큰이 유효한지 검증합니다.
     *
     * 검증 항목:
     * 1. 토큰 형식이 올바른가?
     * 2. 서명이 유효한가? (위조되지 않았는가?)
     * 3. 만료되지 않았는가?
     *
     * @param token 검증할 토큰
     * @return true면 유효, false면 유효하지 않음
     */
    public boolean validateToken(String token) {
        try {
            // 토큰을 파싱하면서 검증
            // 문제가 있으면 예외가 발생합니다
            Jwts.parser()
                    .verifyWith(secretKey)   // 서명 검증에 사용할 키
                    .build()
                    .parseSignedClaims(token);  // 토큰 파싱 및 검증
            return true;
        } catch (ExpiredJwtException e) {
            // 토큰이 만료됨
            logger.warn("JWT 토큰이 만료되었습니다: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            // 지원하지 않는 JWT 형식
            logger.warn("지원하지 않는 JWT 토큰입니다: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            // JWT 구조가 올바르지 않음
            logger.warn("잘못된 JWT 토큰 형식입니다: {}", e.getMessage());
            return false;
        } catch (SecurityException e) {
            // 서명 검증 실패
            logger.warn("JWT 서명 검증에 실패했습니다: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            // 토큰이 비어있음
            logger.warn("JWT 토큰이 비어있습니다: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 토큰이 만료되었는지만 확인합니다.
     * validateToken과 다르게, 다른 문제는 무시하고 만료 여부만 체크합니다.
     *
     * @param token 확인할 토큰
     * @return true면 만료됨, false면 아직 유효함
     */
    public boolean isTokenExpired(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return false;  // 파싱 성공 = 만료되지 않음
        } catch (ExpiredJwtException e) {
            return true;   // 만료됨
        } catch (Exception e) {
            return true;   // 다른 오류도 만료된 것으로 처리
        }
    }

    /**
     * 토큰에서 사용자 이메일(subject)을 추출합니다.
     *
     * @param token JWT 토큰
     * @return 사용자 이메일
     */
    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * 토큰에서 사용자 권한(role)을 추출합니다.
     *
     * @param token JWT 토큰
     * @return 사용자 권한 (ROLE_USER, ROLE_ADMIN)
     */
    public String getRoleFromToken(String token) {
        return parseClaims(token).get("role", String.class);
    }

    /**
     * 토큰에서 Claims(페이로드)를 파싱합니다.
     * 내부 헬퍼 메서드입니다.
     *
     * @param token JWT 토큰
     * @return Claims 객체
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
