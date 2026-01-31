package com.example.jwt.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger(OpenAPI) 설정 클래스입니다.
 *
 * Swagger란?
 * - API 문서를 자동으로 생성하고, 웹 UI에서 API를 테스트할 수 있게 해주는 도구입니다
 * - http://localhost:8080/swagger-ui.html 에서 확인할 수 있습니다
 *
 * 이 설정을 하는 이유:
 * - JWT Bearer 토큰 인증을 Swagger UI에서 사용할 수 있도록 합니다
 * - "Authorize" 버튼이 나타나고, 여기에 토큰을 입력하면
 *   모든 API 요청에 자동으로 Authorization 헤더가 추가됩니다
 *
 * 테스트 순서:
 * 1. /api/auth/login으로 로그인하여 Access Token 획득
 * 2. Swagger UI 우측 상단의 "Authorize" 버튼 클릭
 * 3. "Bearer {토큰}" 형식으로 입력 (예: Bearer eyJhbGciOiJIUzI1...)
 * 4. 이제 인증이 필요한 API들을 테스트할 수 있습니다
 */
@Configuration
public class SwaggerConfig {

    /**
     * OpenAPI 설정 Bean
     *
     * @return 구성된 OpenAPI 객체
     */
    @Bean
    public OpenAPI openAPI() {
        // Security Scheme 이름 (아무 이름이나 가능, 여러 스키마 구분용)
        String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // ========================================
                // API 기본 정보
                // ========================================
                .info(new Info()
                        .title("Spring Security JWT Tutorial API")
                        .description("""
                                Spring Security + JWT 기반 인증 시스템 튜토리얼 API입니다.

                                ## 인증 방법
                                1. /api/auth/signup 으로 회원가입
                                2. /api/auth/login 으로 로그인하여 Access Token 획득
                                3. 우측 상단의 'Authorize' 버튼 클릭
                                4. 'Bearer {토큰}' 형식으로 입력 (Bearer 뒤에 공백 필수!)
                                5. 이제 인증이 필요한 API들을 테스트할 수 있습니다

                                ## 토큰 만료 시
                                - Access Token이 만료되면 /api/auth/token/refresh 로 갱신
                                - Refresh Token도 만료되면 다시 로그인 필요
                                """)
                        .version("1.0.0")
                )

                // ========================================
                // 보안 스키마 정의
                // ========================================
                // JWT Bearer 토큰 인증 방식을 정의합니다
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                // HTTP 기반 인증
                                .type(SecurityScheme.Type.HTTP)
                                // Bearer 토큰 방식
                                .scheme("bearer")
                                // JWT 형식
                                .bearerFormat("JWT")
                                // Swagger UI에 표시될 설명
                                .description("JWT Access Token을 입력하세요. 'Bearer ' 접두사는 자동으로 추가됩니다.")
                        )
                )

                // ========================================
                // 전역 보안 요구사항 설정
                // ========================================
                // 모든 API에 이 보안 스키마를 적용합니다
                // (개별 API에서 @SecurityRequirements로 재정의 가능)
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));
    }
}
