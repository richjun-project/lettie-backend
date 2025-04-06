package com.richjun.dearglobe.domain.auth

import com.richjun.dearglobe.config.jwt.JwtTokenProvider
import com.richjun.dearglobe.domain.auth.dto.LoginRequest
import com.richjun.dearglobe.domain.auth.dto.SignUpRequest
import com.richjun.dearglobe.domain.auth.dto.TokenResponse
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.DuplicateEmailException
import com.richjun.dearglobe.global.exception.InvalidCredentialsException
import com.richjun.dearglobe.global.exception.InvalidTokenException
import com.richjun.dearglobe.global.exception.UserNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider
) {

    @Transactional
    fun signUp(request: SignUpRequest): TokenResponse {
        if (userRepository.existsByEmail(request.email)) {
            throw DuplicateEmailException()
        }

        val user = User(
            email = request.email,
            password = passwordEncoder.encode(request.password),
            nickname = request.nickname,
            countryCode = request.countryCode,
            phoneNumber = request.phoneNumber
        )
        
        userRepository.save(user)
        
        val accessToken = jwtTokenProvider.createAccessToken(user.getEmail())
        val refreshToken = jwtTokenProvider.createRefreshToken(user.getEmail())
        
        user.updateRefreshToken(refreshToken)
        
        return TokenResponse(accessToken, refreshToken)
    }

    @Transactional
    fun login(request: LoginRequest): TokenResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw UserNotFoundException()

        if (!passwordEncoder.matches(request.password, user.password)) {
            throw InvalidCredentialsException()
        }

        val accessToken = jwtTokenProvider.createAccessToken(user.getEmail())
        val refreshToken = jwtTokenProvider.createRefreshToken(user.getEmail())
        
        user.updateRefreshToken(refreshToken)
        
        return TokenResponse(accessToken, refreshToken)
    }

    @Transactional
    fun refresh(refreshToken: String): TokenResponse {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw InvalidTokenException()
        }

        val user = userRepository.findByRefreshToken(refreshToken)
            ?: throw InvalidTokenException()

        val newAccessToken = jwtTokenProvider.createAccessToken(user.getEmail())
        val newRefreshToken = jwtTokenProvider.createRefreshToken(user.getEmail())
        
        user.updateRefreshToken(newRefreshToken)
        
        return TokenResponse(newAccessToken, newRefreshToken)
    }
} 