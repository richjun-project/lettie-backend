package com.richjun.dearglobe.domain.auth

import com.richjun.dearglobe.config.jwt.JwtTokenProvider
import com.richjun.dearglobe.domain.auth.dto.*
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.*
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
        if (userRepository.existsByCountryCodeAndPhoneNumber(request.countryCode, request.phoneNumber)) {
            throw DuplicatePhoneNumberException()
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

        if (user.isDeleted) {
            throw DeletedUserException()
        }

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
            ?: throw UserNotFoundException()

        val email = user.getEmail()
        val maskedEmail = maskEmail(email)

        return FindEmailResponse(email, maskedEmail)
    }

    @Transactional
    fun resetPassword(request: ResetPasswordRequest): ResetPasswordResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw UserNotFoundException()

        val temporaryPassword = generateTemporaryPassword()
        user.updatePassword(passwordEncoder.encode(temporaryPassword))
        emailService.sendPasswordResetEmail(user.getEmail(), temporaryPassword)

        return ResetPasswordResponse()
    }

    @Transactional
    fun changePassword(email: String, request: ChangePasswordRequest): ChangePasswordResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        if (!passwordEncoder.matches(request.currentPassword, user.password)) {
            throw InvalidPasswordException("현재 비밀번호가 일치하지 않습니다.")
        }

        if (request.newPassword != request.newPasswordConfirm) {
            throw InvalidPasswordException("새로운 비밀번호와 확인 비밀번호가 일치하지 않습니다.")
        }

        if (passwordEncoder.matches(request.newPassword, user.password)) {
            throw InvalidPasswordException("새로운 비밀번호는 현재 비밀번호와 달라야 합니다.")
        }

        user.updatePassword(passwordEncoder.encode(request.newPassword))
        userRepository.save(user)

        return ChangePasswordResponse()
    }

    @Transactional(readOnly = true)
    fun verifyToken(request: VerifyTokenRequest): VerifyTokenResponse {
        return try {
            if (jwtTokenProvider.validateToken(request.token)) {
                val email = jwtTokenProvider.getEmail(request.token)
                val user = userRepository.findByEmail(email)
                
                if (user != null && !user.isDeleted) {
                    VerifyTokenResponse(
                        isValid = true,
                        email = email,
                        message = "유효한 토큰입니다."
                    )
                } else {
                    VerifyTokenResponse(
                        isValid = false,
                        message = "사용자를 찾을 수 없거나 삭제된 사용자입니다."
                    )
                }
            } else {
                VerifyTokenResponse(
                    isValid = false,
                    message = "유효하지 않은 토큰입니다."
                )
            }
        } catch (e: Exception) {
            VerifyTokenResponse(
                isValid = false,
                message = "토큰 검증 중 오류가 발생했습니다: ${e.message}"
            )
        }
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