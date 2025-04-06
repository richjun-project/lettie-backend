package com.richjun.dearglobe.domain.auth

import com.richjun.dearglobe.config.jwt.JwtTokenProvider
import com.richjun.dearglobe.domain.auth.dto.*
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.DuplicateEmailException
import com.richjun.dearglobe.global.exception.InvalidCredentialsException
import com.richjun.dearglobe.global.exception.InvalidTokenException
import com.richjun.dearglobe.global.exception.UserNotFoundException
import com.richjun.dearglobe.global.service.EmailService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.random.Random

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider,
    private val emailService: EmailService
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

    @Transactional(readOnly = true)
    fun findEmail(request: FindEmailRequest): FindEmailResponse {
        val user = userRepository.findByCountryCodeAndPhoneNumber(request.countryCode, request.phoneNumber)
            ?: throw UserNotFoundException("해당 전화번호로 등록된 계정을 찾을 수 없습니다.")

        val email = user.getEmail()
        val maskedEmail = maskEmail(email)

        return FindEmailResponse(email, maskedEmail)
    }

    @Transactional
    fun resetPassword(request: ResetPasswordRequest): ResetPasswordResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw UserNotFoundException("해당 이메일로 등록된 계정을 찾을 수 없습니다.")
        println("user = ${user.getEmail()}");

        val temporaryPassword = generateTemporaryPassword()
        println("temporaryPassword = $temporaryPassword");
        user.updatePassword(passwordEncoder.encode(temporaryPassword))
        println("temporaryPassword = $temporaryPassword");
        
        emailService.sendPasswordResetEmail(user.getEmail(), temporaryPassword)
        println("sendmeail = ${user.getEmail()}");
        
        return ResetPasswordResponse()
    }

    private fun generateTemporaryPassword(): String {
        val charPool = ('a'..'z') + ('A'..'Z') + ('0'..'9') + "!@#$%^&*"
        return (1..12)
            .map { Random.nextInt(0, charPool.size) }
            .map(charPool::get)
            .joinToString("")
    }

    private fun maskEmail(email: String): String {
        val atIndex = email.indexOf('@')
        if (atIndex <= 1) return email

        val localPart = email.substring(0, atIndex)
        val domain = email.substring(atIndex)

        val maskedLength = (localPart.length * 0.6).toInt()
        val visibleLength = localPart.length - maskedLength

        return localPart.substring(0, visibleLength) +
                "*".repeat(maskedLength) +
                domain
    }
} 