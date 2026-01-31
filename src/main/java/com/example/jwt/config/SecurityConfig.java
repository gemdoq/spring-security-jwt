package com.example.jwt.config;

import com.example.jwt.security.CustomAccessDeniedHandler;
import com.example.jwt.security.CustomAuthenticationEntryPoint;
import com.example.jwt.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 설정 클래스입니다.
 *
 * Spring Security란?
 * - Spring 기반 애플리케이션의 보안(인증, 인가)을 담당하는 프레임워크입니다
 * - 인증(Authentication): "누구인가?" - 로그인
 * - 인가(Authorization): "무엇을 할 수 있는가?" - 권한 확인
 *
 * @Configuration: 이 클래스가 설정 클래스임을 나타냅니다
 * @EnableWebSecurity: Spring Security 웹 보안을 활성화합니다
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // JWT 인증 필터 (요청마다 토큰 검증)
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // 인증 실패 시 처리 (401)
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;

    // 권한 부족 시 처리 (403)
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomAuthenticationEntryPoint authenticationEntryPoint,
            CustomAccessDeniedHandler accessDeniedHandler
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    /**
     * Security Filter Chain 설정
     *
     * Filter Chain이란?
     * - 요청이 들어오면 여러 개의 필터를 순서대로 거칩니다
     * - 각 필터가 특정 보안 기능을 담당합니다
     * - 여기서 어떤 필터를 사용할지, 어떤 URL에 어떤 권한이 필요한지 설정합니다
     *
     * @param http HttpSecurity 객체 (보안 설정을 빌더 패턴으로 구성)
     * @return 구성된 SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ========================================
                // CSRF 보호 비활성화
                // ========================================
                // CSRF(Cross-Site Request Forgery): 사이트 간 요청 위조 공격
                // - 세션 기반 인증에서는 CSRF 토큰이 필요합니다
                // - JWT 토큰 기반 인증에서는 토큰 자체가 CSRF 방어 역할을 하므로 비활성화합니다
                // - 매 요청마다 Authorization 헤더에 토큰을 보내기 때문에 안전합니다
                .csrf(csrf -> csrf.disable())

                // ========================================
                // 세션 관리 정책
                // ========================================
                // STATELESS: 세션을 사용하지 않음
                // - JWT는 토큰 자체에 사용자 정보가 담겨 있어서 서버에 상태를 저장할 필요가 없습니다
                // - 서버 확장(Scale-out)에 유리합니다
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // ========================================
                // URL별 접근 권한 설정
                // ========================================
                .authorizeHttpRequests(auth -> auth
                        // 인증 없이 접근 가능한 경로들 (화이트리스트)
                        // - 회원가입, 로그인은 당연히 인증 없이 가능해야 합니다
                        // - Swagger UI도 개발 편의를 위해 열어둡니다
                        // - H2 콘솔도 개발용으로 열어둡니다
                        .requestMatchers(
                                "/api/auth/signup",        // 회원가입
                                "/api/auth/login",         // 로그인
                                "/api/auth/token/refresh", // 토큰 리프레쉬 (Refresh Token으로 검증)
                                "/swagger-ui/**",          // Swagger UI 페이지
                                "/swagger-ui.html",        // Swagger UI 진입점
                                "/v3/api-docs/**",         // OpenAPI 문서
                                "/h2-console/**"           // H2 DB 콘솔
                        ).permitAll()

                        // 관리자 전용 경로
                        // - ROLE_ADMIN 권한이 있어야 접근 가능합니다
                        // - hasRole("ADMIN")은 자동으로 "ROLE_" 접두사를 붙여서 확인합니다
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // 그 외 모든 요청은 인증 필요
                        // - 로그인한 사용자만 접근 가능합니다
                        .anyRequest().authenticated()
                )

                // ========================================
                // 예외 처리 설정
                // ========================================
                .exceptionHandling(exception -> exception
                        // 인증되지 않은 사용자가 보호된 리소스에 접근할 때 (401)
                        .authenticationEntryPoint(authenticationEntryPoint)
                        // 인증은 됐지만 권한이 부족할 때 (403)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                // ========================================
                // JWT 인증 필터 추가
                // ========================================
                // UsernamePasswordAuthenticationFilter 앞에 JWT 필터를 추가합니다
                // - 모든 요청에서 먼저 JWT 토큰을 검사합니다
                // - 토큰이 유효하면 SecurityContext에 인증 정보를 저장합니다
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // ========================================
                // H2 콘솔을 위한 설정
                // ========================================
                // H2 콘솔은 iframe을 사용하므로 X-Frame-Options 헤더를 비활성화해야 합니다
                // 프로덕션에서는 제거해야 합니다!
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    /**
     * 비밀번호 암호화에 사용할 PasswordEncoder Bean 등록
     *
     * BCrypt란?
     * - 단방향 해시 함수입니다 (암호화는 가능하지만 복호화는 불가능)
     * - 같은 비밀번호도 매번 다른 해시값을 생성합니다 (salt 사용)
     * - 레인보우 테이블 공격에 강합니다
     * - 의도적으로 느리게 설계되어 무차별 대입 공격에 강합니다
     *
     * 사용 예:
     * - 회원가입 시: passwordEncoder.encode("1234") → "$2a$10$..."
     * - 로그인 시: passwordEncoder.matches("1234", 저장된해시) → true/false
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager Bean 등록
     *
     * AuthenticationManager란?
     * - Spring Security에서 인증을 처리하는 핵심 인터페이스입니다
     * - 로그인 요청이 들어오면 사용자 정보를 확인하고 인증 처리를 합니다
     *
     * 우리 프로젝트에서는 JWT를 직접 생성하므로 많이 사용하지 않지만,
     * 혹시 필요할 수 있어서 Bean으로 등록해둡니다.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration
    ) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
