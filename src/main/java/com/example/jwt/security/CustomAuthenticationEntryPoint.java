package com.example.jwt.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 인증되지 않은 사용자가 보호된 리소스에 접근할 때 처리하는 클래스입니다.
 *
 * 언제 호출되나요?
 * - JWT 토큰 없이 인증이 필요한 API에 접근할 때
 * - JWT 토큰이 만료되었을 때
 * - JWT 토큰이 유효하지 않을 때
 *
 * AuthenticationEntryPoint란?
 * - Spring Security에서 인증 실패 시 실행되는 진입점입니다
 * - 기본적으로는 로그인 페이지로 리다이렉트하지만,
 *   REST API에서는 JSON 에러 응답을 반환하도록 커스터마이징합니다
 *
 * 왜 커스터마이징하나요?
 * - 기본 동작은 HTML 로그인 페이지로 리다이렉트입니다
 * - REST API에서는 JSON 형태의 에러 응답이 필요합니다
 * - 프론트엔드가 에러를 파싱해서 적절한 처리를 할 수 있도록 합니다
 */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);

    // Java 객체를 JSON으로 변환하기 위한 ObjectMapper
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 인증 실패 시 호출되는 메서드입니다.
     *
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param authException 인증 실패 예외
     */
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        // JwtAuthenticationFilter에서 설정한 토큰 만료 여부 확인
        Boolean tokenExpired = (Boolean) request.getAttribute(JwtAuthenticationFilter.TOKEN_EXPIRED_ATTRIBUTE);

        // 에러 응답 데이터 구성
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("path", request.getRequestURI());

        if (Boolean.TRUE.equals(tokenExpired)) {
            // 토큰이 만료된 경우
            // 클라이언트는 이 응답을 받으면 Refresh Token으로 새 Access Token을 발급받아야 합니다
            logger.warn("Access Token 만료: requestURI={}", request.getRequestURI());

            errorResponse.put("status", HttpStatus.UNAUTHORIZED.value());
            errorResponse.put("error", "Token Expired");
            errorResponse.put("code", "AUTH_TOKEN_EXPIRED");
            errorResponse.put("message", "Access Token이 만료되었습니다. Refresh Token으로 토큰을 갱신해주세요.");
        } else {
            // 일반적인 인증 실패 (토큰 없음, 잘못된 토큰 등)
            logger.error("인증 실패: requestURI={}, message={}",
                    request.getRequestURI(), authException.getMessage());

            errorResponse.put("status", HttpStatus.UNAUTHORIZED.value());
            errorResponse.put("error", "Unauthorized");
            errorResponse.put("code", "AUTH_FAILED");
            errorResponse.put("message", "인증에 실패했습니다. 로그인이 필요합니다.");
        }

        // HTTP 응답 설정
        response.setStatus(HttpStatus.UNAUTHORIZED.value());           // 401 상태 코드
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);     // Content-Type: application/json
        response.setCharacterEncoding("UTF-8");                        // 한글 깨짐 방지

        // JSON으로 변환하여 응답 본문에 작성
        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
