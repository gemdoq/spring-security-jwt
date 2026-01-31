package com.example.jwt.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 관리자 전용 API 엔드포인트를 제공하는 컨트롤러입니다.
 *
 * 이 컨트롤러의 모든 API는 ROLE_ADMIN 권한이 필요합니다.
 * SecurityConfig에서 /api/admin/** 경로는 hasRole("ADMIN")으로 설정되어 있습니다.
 *
 * 권한 테스트용 컨트롤러:
 * - ROLE_USER 권한으로 접근하면 → 403 Forbidden (CustomAccessDeniedHandler 동작)
 * - ROLE_ADMIN 권한으로 접근하면 → 200 OK
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "관리자", description = "관리자 전용 API (ROLE_ADMIN 필요)")
public class AdminController {

    /**
     * 관리자 권한 테스트용 API
     *
     * 이 API는 ROLE_ADMIN 권한이 있어야 접근할 수 있습니다.
     * ROLE_USER로 접근하면 403 Forbidden이 반환됩니다.
     *
     * 테스트 방법:
     * 1. 회원가입 후 로그인 (기본 권한: ROLE_USER)
     * 2. 이 API 호출 → 403 Forbidden 확인
     *
     * 관리자 테스트:
     * - H2 콘솔에서 직접 사용자의 role을 ROLE_ADMIN으로 변경하거나
     * - 회원가입 로직을 수정하여 특정 이메일은 ROLE_ADMIN으로 설정
     *
     * @param email 현재 인증된 사용자의 이메일
     * @return 관리자 전용 메시지
     */
    @GetMapping("/test")
    @Operation(summary = "관리자 권한 테스트",
            description = "ROLE_ADMIN 권한이 있어야 접근할 수 있습니다. ROLE_USER로 접근하면 403 Forbidden이 반환됩니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "접근 성공 (ROLE_ADMIN 권한 보유)"),
            @ApiResponse(responseCode = "401", description = "인증 필요 (Access Token 없음 또는 만료)"),
            @ApiResponse(responseCode = "403", description = "접근 거부 (ROLE_ADMIN 권한 없음)")
    })
    public ResponseEntity<Map<String, String>> adminTest(@AuthenticationPrincipal String email) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "관리자 페이지에 접근했습니다!");
        response.put("email", email);
        response.put("info", "이 메시지가 보인다면 ROLE_ADMIN 권한이 있는 것입니다.");

        return ResponseEntity.ok(response);
    }
}
