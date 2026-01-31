package com.example.jwt.service;

import com.example.jwt.dto.*;
import com.example.jwt.entity.RefreshTokenEntity;
import com.example.jwt.entity.UserEntity;
import com.example.jwt.repository.RefreshTokenRepository;
import com.example.jwt.repository.UserRepository;
import com.example.jwt.security.JwtProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 인증 관련 비즈니스 로직을 처리하는 서비스입니다.
 *
 * 주요 기능:
 * - 회원가입 (signup)
 * - 로그인 (login)
 * - 로그아웃 (logout)
 * - 토큰 리프레쉬 (refreshToken)
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    // Access Token 유효기간 (초) - 환경변수에서 주입
    @Value("${jwt.access-token-expiry}")
    private long accessTokenExpiry;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    /**
     * 회원가입을 처리합니다.
     *
     * 처리 순서:
     * 1. 이메일 중복 확인
     * 2. 비밀번호 암호화
     * 3. 사용자 정보 저장
     * 4. 응답 DTO 반환
     *
     * @param request 회원가입 요청 DTO
     * @return 생성된 사용자 정보
     * @throws IllegalArgumentException 이메일이 이미 존재하는 경우
     */
    public SignUpResponseDto signup(SignUpRequestDto request) {
        // 1. 이메일 중복 확인
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다: " + request.getEmail());
        }

        // 2. 비밀번호 암호화
        // BCrypt는 매번 다른 해시값을 생성하므로 안전합니다
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 3. 사용자 정보 저장
        // 기본 권한은 ROLE_USER로 설정
        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .password(encodedPassword)
                .name(request.getName())
                .role(UserEntity.Role.ROLE_USER)
                .build();

        UserEntity savedUser = userRepository.save(user);

        logger.info("회원가입 완료: email={}", savedUser.getEmail());

        // 4. 응답 DTO 반환
        return SignUpResponseDto.from(savedUser);
    }

    /**
     * 로그인을 처리합니다.
     *
     * 처리 순서:
     * 1. 이메일로 사용자 조회
     * 2. 비밀번호 확인
     * 3. Access Token 생성
     * 4. Refresh Token 생성 및 DB 저장
     * 5. 응답 DTO 반환
     *
     * @param request 로그인 요청 DTO
     * @return Access Token, Refresh Token 등 로그인 정보
     * @throws IllegalArgumentException 이메일 또는 비밀번호가 틀린 경우
     */
    public LoginResponseDto login(LoginRequestDto request) {
        // 1. 이메일로 사용자 조회
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다."));

        // 2. 비밀번호 확인
        // passwordEncoder.matches(평문, 암호화된비밀번호)로 비교합니다
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        // 3. Access Token 생성
        String accessToken = jwtProvider.createAccessToken(
                user.getEmail(),
                user.getRole().name()
        );

        // 4. Refresh Token 생성 및 DB 저장
        String refreshToken = jwtProvider.createRefreshToken(
                user.getEmail(),
                request.isRememberMe()
        );

        // Refresh Token 만료 시간 계산
        long refreshTokenExpiryMillis = jwtProvider.getRefreshTokenExpiryMillis(request.isRememberMe());
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(refreshTokenExpiryMillis / 1000);

        // DB에 저장
        RefreshTokenEntity refreshTokenEntity = RefreshTokenEntity.builder()
                .user(user)
                .token(refreshToken)
                .expiresAt(expiresAt)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        logger.info("로그인 성공: email={}, rememberMe={}", user.getEmail(), request.isRememberMe());

        // 5. 응답 DTO 반환
        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(accessTokenExpiry)
                .tokenType("Bearer")
                .build();
    }

    /**
     * 로그아웃을 처리합니다.
     *
     * JWT는 Stateless이므로 Access Token을 무효화할 수 없습니다.
     * 대신 Refresh Token을 DB에서 삭제하여,
     * 이후 토큰 갱신을 막습니다.
     *
     * @param request 로그아웃 요청 DTO (Refresh Token 포함)
     */
    public void logout(LogoutRequestDto request) {
        // Refresh Token을 DB에서 삭제
        refreshTokenRepository.deleteByToken(request.getRefreshToken());

        logger.info("로그아웃 완료");
    }

    /**
     * Access Token을 갱신합니다.
     *
     * 처리 순서:
     * 1. Refresh Token으로 DB 조회
     * 2. 토큰 유효성 검증 (만료 여부, JWT 서명 등)
     * 3. 새 Access Token 생성
     * 4. 응답 DTO 반환
     *
     * @param request 토큰 리프레쉬 요청 DTO (Refresh Token 포함)
     * @return 새 Access Token 정보
     * @throws IllegalArgumentException 토큰이 유효하지 않은 경우
     */
    public TokenRefreshResponseDto refreshToken(TokenRefreshRequestDto request) {
        // 1. Refresh Token으로 DB 조회
        RefreshTokenEntity refreshTokenEntity = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 Refresh Token입니다."));

        // 2. 토큰 만료 여부 확인 (DB에 저장된 만료 시간 기준)
        if (refreshTokenEntity.isExpired()) {
            // 만료된 토큰은 DB에서 삭제
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new IllegalArgumentException("Refresh Token이 만료되었습니다. 다시 로그인해주세요.");
        }

        // 3. JWT 서명 검증
        if (!jwtProvider.validateToken(request.getRefreshToken())) {
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new IllegalArgumentException("유효하지 않은 Refresh Token입니다.");
        }

        // 4. 새 Access Token 생성
        UserEntity user = refreshTokenEntity.getUser();
        String newAccessToken = jwtProvider.createAccessToken(
                user.getEmail(),
                user.getRole().name()
        );

        logger.info("토큰 갱신 완료: email={}", user.getEmail());

        // 5. 응답 DTO 반환
        return TokenRefreshResponseDto.builder()
                .accessToken(newAccessToken)
                .expiresIn(accessTokenExpiry)
                .tokenType("Bearer")
                .build();
    }
}
