package com.example.jwt.service;

import com.example.jwt.entity.UserEntity;
import com.example.jwt.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

/**
 * 회원 관련 비즈니스 로직을 처리하는 서비스입니다.
 *
 * UserDetailsService란?
 * - Spring Security에서 사용자 정보를 조회하는 인터페이스입니다
 * - loadUserByUsername 메서드를 구현해야 합니다
 * - 우리 프로젝트에서는 직접 로그인 로직을 구현하므로 크게 사용하지 않지만,
 *   Spring Security의 표준 방식을 따르기 위해 구현해둡니다
 *
 * @Transactional(readOnly = true)
 * - 이 클래스의 모든 메서드에 읽기 전용 트랜잭션을 적용합니다
 * - 성능 최적화: DB가 읽기 전용임을 알고 최적화합니다
 * - 쓰기 작업이 필요한 메서드에는 별도로 @Transactional을 붙입니다
 */
@Service
@Transactional(readOnly = true)
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 이메일로 사용자를 조회합니다.
     *
     * @param email 조회할 이메일
     * @return 해당 이메일의 사용자
     * @throws IllegalArgumentException 사용자를 찾을 수 없는 경우
     */
    public UserEntity findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("해당 이메일의 사용자를 찾을 수 없습니다: " + email));
    }

    /**
     * 이메일 중복 여부를 확인합니다.
     *
     * @param email 확인할 이메일
     * @return true면 이미 존재함, false면 사용 가능
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Spring Security의 UserDetailsService 구현
     *
     * 이 메서드는 Spring Security가 내부적으로 사용합니다.
     * 우리 프로젝트에서는 AuthService에서 직접 로그인 로직을 구현하지만,
     * 필요할 때를 대비하여 구현해둡니다.
     *
     * @param username 사용자 식별자 (우리는 이메일 사용)
     * @return UserDetails 객체 (Spring Security가 사용하는 사용자 정보)
     * @throws UsernameNotFoundException 사용자를 찾을 수 없는 경우
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 이메일로 사용자 조회
        UserEntity user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));

        // Spring Security의 User 객체로 변환
        // - username: 이메일
        // - password: 암호화된 비밀번호
        // - authorities: 권한 목록
        return new User(
                user.getEmail(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
