package com.richjun.dearglobe.domain.user

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

/**
 * Spring Security의 UserDetailsService 구현체
 * username 파라미터는 실제로 사용자의 이메일을 의미합니다.
 */
@Service
class CustomUserDetailsService(
    private val userRepository: UserRepository
) : EmailBasedUserDetailsService {

    /**
     * 이메일을 사용하여 사용자를 찾습니다.
     * @param email 사용자의 이메일
     * @return UserDetails 구현체
     * @throws UsernameNotFoundException 사용자를 찾을 수 없는 경우
     */
    override fun loadUserByEmail(email: String): UserDetails {
        val user = userRepository.findByEmail(email)
            ?: throw UsernameNotFoundException("사용자를 찾을 수 없습니다: $email")
        return CustomUserDetails(user)
    }

    /**
     * 이메일을 사용하여 사용자를 찾습니다.
     * @param username 사용자의 이메일
     * @return UserDetails 구현체
     * @throws UsernameNotFoundException 사용자를 찾을 수 없는 경우
     */
    override fun loadUserByUsername(username: String): UserDetails {
        return loadUserByEmail(username)
    }
} 