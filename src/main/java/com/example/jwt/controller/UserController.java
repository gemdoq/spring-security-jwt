package com.example.jwt.controller;

import com.example.jwt.entity.UserEntity;
import com.example.jwt.service.UserService;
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
 * 사용자 관련 API 엔드포인트를 제공하는 컨트롤러입니다.
 *
 * 이 컨트롤러의 모든 API는 인증이 필요합니다 (SecurityConfig에서 설정)
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "사용자", description = "사용자 정보 관련 API")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 현재 로그인한 사용자의 정보를 반환합니다.
     *
     * 인증 테스트용 엔드포인트입니다.
     * Access Token이 있어야 호출할 수 있습니다.
     *
     * @AuthenticationPrincipal이란?
     * - Spring Security의 SecurityContext에서 현재 인증된 사용자 정보를 가져옵니다
     * - JwtAuthenticationFilter에서 SecurityContextHolder.getContext().setAuthentication()으로
     *   설정한 principal(사용자 이메일)이 여기로 주입됩니다
     *
     * @param email 현재 인증된 사용자의 이메일 (JWT에서 추출)
     * @return 현재 사용자 정보
     */
    @GetMapping("/me")
    @Operation(summary = "내 정보 조회", description = "현재 로그인한 사용자의 정보를 반환합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공"),
            @ApiResponse(responseCode = "401", description = "인증 필요 (Access Token 없음 또는 만료)")
    })
    public ResponseEntity<Map<String, Object>> getCurrentUser(@AuthenticationPrincipal String email) {
        // 이메일로 사용자 조회
        UserEntity user = userService.findByEmail(email);

        // 응답 데이터 구성 (비밀번호는 제외!)
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("email", user.getEmail());
        response.put("name", user.getName());
        response.put("role", user.getRole().name());

        return ResponseEntity.ok(response);
    }
}
