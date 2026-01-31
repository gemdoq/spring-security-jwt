package com.example.jwt.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 인증은 되었지만 권한이 부족한 경우 처리하는 클래스입니다.
 *
 * 401 vs 403 차이:
 * - 401 Unauthorized: 인증이 안 됨 (로그인 안 함, 토큰 없음/만료)
 *   → CustomAuthenticationEntryPoint가 처리
 *
 * - 403 Forbidden: 인증은 됐는데 권한이 없음 (일반 사용자가 관리자 페이지 접근)
 *   → CustomAccessDeniedHandler가 처리 (이 클래스)
 *
 * 예시:
 * - ROLE_USER 권한을 가진 사용자가 ROLE_ADMIN이 필요한 /api/admin/test에 접근
 * - 인증은 되어 있으므로 401이 아닌 403 응답을 반환합니다
 *
 * AccessDeniedHandler란?
 * - Spring Security에서 접근 거부 시 실행되는 핸들러입니다
 * - 기본적으로는 403 에러 페이지를 보여주지만,
 *   REST API에서는 JSON 에러 응답을 반환하도록 커스터마이징합니다
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 접근 거부 시 호출되는 메서드입니다.
     *
     * @param request HTTP 요청 객체
     * @param response HTTP 응답 객체
     * @param accessDeniedException 접근 거부 예외
     */
    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {

        logger.error("접근 거부: requestURI={}, message={}",
                request.getRequestURI(), accessDeniedException.getMessage());

        // 에러 응답 데이터 구성
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", HttpStatus.FORBIDDEN.value());
        errorResponse.put("error", "Forbidden");
        errorResponse.put("code", "ACCESS_DENIED");
        errorResponse.put("message", "접근 권한이 없습니다. 이 기능은 관리자만 사용할 수 있습니다.");
        errorResponse.put("path", request.getRequestURI());

        // HTTP 응답 설정
        response.setStatus(HttpStatus.FORBIDDEN.value());              // 403 상태 코드
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);     // Content-Type: application/json
        response.setCharacterEncoding("UTF-8");                        // 한글 깨짐 방지

        // JSON으로 변환하여 응답 본문에 작성
        objectMapper.writeValue(response.getWriter(), errorResponse);
    }
}
