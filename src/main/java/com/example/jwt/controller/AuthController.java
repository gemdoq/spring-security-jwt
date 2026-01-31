package com.example.jwt.controller;

import com.example.jwt.dto.*;
import com.example.jwt.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 인증 관련 API 엔드포인트를 제공하는 컨트롤러입니다.
 *
 * 제공하는 API:
 * - POST /api/auth/signup - 회원가입
 * - POST /api/auth/login - 로그인
 * - POST /api/auth/logout - 로그아웃
 * - POST /api/auth/token/refresh - 토큰 리프레쉬
 *
 * @RestController: @Controller + @ResponseBody
 * - 모든 메서드의 반환값이 JSON으로 변환됩니다
 *
 * @RequestMapping("/api/auth"): 이 컨트롤러의 모든 엔드포인트는 /api/auth로 시작합니다
 *
 * @Tag: Swagger에서 API를 그룹화할 때 사용합니다
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "인증", description = "회원가입, 로그인, 로그아웃, 토큰 리프레쉬 API")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 회원가입 API
     *
     * @Operation: Swagger에서 이 API의 설명을 추가합니다
     * @ApiResponses: 가능한 응답들을 문서화합니다
     * @SecurityRequirements(): 빈 배열로 설정하여 이 API는 인증이 필요 없음을 표시
     *
     * @Valid: 요청 DTO의 검증 어노테이션(@NotBlank, @Email 등)을 실행합니다
     *
     * @param request 회원가입 요청 DTO
     * @return 생성된 사용자 정보와 201 Created 상태코드
     */
    @PostMapping("/signup")
    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "회원가입 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 (이메일 중복, 입력값 검증 실패 등)")
    })
    @SecurityRequirements()  // 인증 불필요
    public ResponseEntity<SignUpResponseDto> signup(@Valid @RequestBody SignUpRequestDto request) {
        SignUpResponseDto response = authService.signup(request);
        // 201 Created: 리소스가 성공적으로 생성됨
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 로그인 API
     *
     * @param request 로그인 요청 DTO (이메일, 비밀번호, rememberMe)
     * @return Access Token, Refresh Token과 200 OK 상태코드
     */
    @PostMapping("/login")
    @Operation(summary = "로그인", description = "이메일과 비밀번호로 로그인하여 JWT 토큰을 발급받습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "로그인 성공",
                    content = @Content(schema = @Schema(implementation = LoginResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "인증 실패 (이메일 또는 비밀번호 불일치)")
    })
    @SecurityRequirements()  // 인증 불필요
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        LoginResponseDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 로그아웃 API
     *
     * 이 API는 인증이 필요합니다 (SecurityConfig에서 설정)
     * Authorization 헤더에 Access Token이 필요합니다
     *
     * @param request 로그아웃 요청 DTO (Refresh Token)
     * @return 로그아웃 성공 메시지와 200 OK 상태코드
     */
    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "Refresh Token을 무효화하여 로그아웃합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "로그아웃 성공"),
            @ApiResponse(responseCode = "401", description = "인증 필요 (Access Token 없음 또는 만료)")
    })
    public ResponseEntity<Map<String, String>> logout(@Valid @RequestBody LogoutRequestDto request) {
        authService.logout(request);

        // 간단한 성공 메시지 반환
        Map<String, String> response = new HashMap<>();
        response.put("message", "로그아웃되었습니다.");

        return ResponseEntity.ok(response);
    }

    /**
     * 토큰 리프레쉬 API
     *
     * Access Token이 만료되었을 때 Refresh Token으로 새 Access Token을 발급받습니다.
     * 이 API는 Access Token 없이도 호출 가능합니다 (Refresh Token으로 검증)
     *
     * @param request 토큰 리프레쉬 요청 DTO (Refresh Token)
     * @return 새 Access Token과 200 OK 상태코드
     */
    @PostMapping("/token/refresh")
    @Operation(summary = "토큰 갱신", description = "Refresh Token으로 새로운 Access Token을 발급받습니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "토큰 갱신 성공",
                    content = @Content(schema = @Schema(implementation = TokenRefreshResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Refresh Token이 유효하지 않거나 만료됨")
    })
    @SecurityRequirements()  // 인증 불필요 (Refresh Token으로 검증)
    public ResponseEntity<TokenRefreshResponseDto> refreshToken(@Valid @RequestBody TokenRefreshRequestDto request) {
        TokenRefreshResponseDto response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 예외 처리 핸들러
     *
     * 이 컨트롤러에서 발생하는 IllegalArgumentException을 처리합니다.
     * - 이메일 중복
     * - 로그인 실패
     * - 토큰 검증 실패
     *
     * @ExceptionHandler: 특정 예외가 발생했을 때 이 메서드가 호출됩니다
     *
     * @param e 발생한 예외
     * @return 에러 메시지와 400 Bad Request 상태코드
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", e.getMessage());

        return ResponseEntity.badRequest().body(error);
    }
}
