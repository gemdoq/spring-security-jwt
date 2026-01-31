package com.example.jwt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT 토큰을 검증하는 Security 필터입니다.
 *
 * 필터(Filter)란?
 * - 요청이 컨트롤러에 도달하기 전에 먼저 실행되는 코드입니다
 * - 모든 HTTP 요청을 가로채서 특정 작업을 수행할 수 있습니다
 * - 여기서는 JWT 토큰을 검증하고 사용자 인증 정보를 설정합니다
 *
 * 필터 실행 순서:
 * 클라이언트 → 필터1 → 필터2 → ... → 컨트롤러 → 서비스 → ...
 *
 * OncePerRequestFilter를 상속하는 이유:
 * - 하나의 요청에 대해 필터가 한 번만 실행되도록 보장합니다
 * - 일반 Filter는 포워딩 등으로 여러 번 실행될 수 있습니다
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    /**
     * 토큰 만료 여부를 Request에 저장할 때 사용하는 키
     * CustomAuthenticationEntryPoint에서 이 값을 확인하여
     * 토큰 만료 에러와 일반 인증 에러를 구분합니다
     */
    public static final String TOKEN_EXPIRED_ATTRIBUTE = "TOKEN_EXPIRED";

    private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    /**
     * 실제 필터 로직이 구현되는 메서드입니다.
     * 모든 HTTP 요청마다 이 메서드가 실행됩니다.
     *
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param filterChain 다음 필터로 요청을 전달하는 체인
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. 요청에서 JWT 토큰 추출
        String token = resolveToken(request);

        // 2. 토큰이 있는 경우에만 검증 진행
        if (token != null) {
            try {
                // 3. 토큰 유효성 검증
                if (jwtProvider.validateToken(token)) {
                    // 4. 토큰이 유효하면: 사용자 정보 추출
                    String email = jwtProvider.getEmailFromToken(token);
                    String role = jwtProvider.getRoleFromToken(token);

                    // 5. Spring Security의 인증 객체 생성
                    // UsernamePasswordAuthenticationToken: Spring Security가 사용하는 인증 객체
                    // - principal: 인증된 사용자 (여기서는 이메일)
                    // - credentials: 보통 비밀번호인데, 이미 인증되었으므로 null
                    // - authorities: 사용자의 권한 목록
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority(role))
                            );

                    // 6. SecurityContext에 인증 정보 저장
                    // 이제 이 요청은 "인증된 사용자의 요청"으로 처리됩니다
                    // 컨트롤러에서 @AuthenticationPrincipal로 사용자 정보를 가져올 수 있습니다
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    logger.debug("인증 성공: email={}, role={}", email, role);
                } else {
                    // 7. 토큰이 유효하지 않은 경우
                    // 토큰 만료인지 확인하여 attribute에 저장
                    if (jwtProvider.isTokenExpired(token)) {
                        request.setAttribute(TOKEN_EXPIRED_ATTRIBUTE, true);
                        logger.debug("토큰 만료됨");
                    }
                }
            } catch (Exception e) {
                // 8. 토큰 처리 중 예외 발생
                logger.error("JWT 토큰 처리 중 오류 발생: {}", e.getMessage());
                // 토큰 만료로 인한 예외인지 확인
                if (jwtProvider.isTokenExpired(token)) {
                    request.setAttribute(TOKEN_EXPIRED_ATTRIBUTE, true);
                }
            }
        }

        // 9. 다음 필터로 요청 전달
        // 토큰이 없거나 유효하지 않아도 일단 다음으로 전달합니다
        // 인증이 필요한 엔드포인트는 SecurityConfig에서 설정하고,
        // 인증되지 않은 요청은 CustomAuthenticationEntryPoint에서 처리합니다
        filterChain.doFilter(request, response);
    }

    /**
     * HTTP 요청에서 JWT 토큰을 추출합니다.
     *
     * 토큰 위치:
     * - Authorization 헤더: "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6..."
     *
     * Bearer 토큰이란?
     * - OAuth 2.0에서 정의한 인증 방식입니다
     * - "Bearer"는 "이 토큰을 가진 사람"이라는 의미입니다
     * - 형식: "Bearer {토큰문자열}"
     *
     * @param request HTTP 요청 객체
     * @return JWT 토큰 문자열 (없으면 null)
     */
    private String resolveToken(HttpServletRequest request) {
        // Authorization 헤더 값 가져오기
        String bearerToken = request.getHeader("Authorization");

        // "Bearer "로 시작하는지 확인하고, 토큰 부분만 추출
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);  // "Bearer " 이후의 문자열 반환
        }

        return null;
    }
}
