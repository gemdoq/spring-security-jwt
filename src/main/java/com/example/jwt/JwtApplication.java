package com.example.jwt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 애플리케이션의 시작점입니다.
 *
 * @SpringBootApplication 어노테이션은 다음 3가지를 포함합니다:
 * - @Configuration: 이 클래스가 설정 클래스임을 나타냄
 * - @EnableAutoConfiguration: Spring Boot의 자동 설정 활성화
 * - @ComponentScan: 현재 패키지와 하위 패키지에서 컴포넌트(@Component, @Service, @Repository 등)를 스캔
 */
@SpringBootApplication
public class JwtApplication {

    public static void main(String[] args) {
        // Spring Boot 애플리케이션을 시작합니다
        SpringApplication.run(JwtApplication.class, args);
    }

}
