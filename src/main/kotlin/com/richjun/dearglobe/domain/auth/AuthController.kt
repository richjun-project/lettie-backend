package com.richjun.dearglobe.domain.auth

import com.richjun.dearglobe.domain.auth.dto.LoginRequest
import com.richjun.dearglobe.domain.auth.dto.RefreshTokenRequest
import com.richjun.dearglobe.domain.auth.dto.SignUpRequest
import com.richjun.dearglobe.domain.auth.dto.TokenResponse
import com.richjun.dearglobe.domain.auth.dto.FindEmailRequest
import com.richjun.dearglobe.domain.auth.dto.FindEmailResponse
import com.richjun.dearglobe.domain.auth.dto.ResetPasswordRequest
import com.richjun.dearglobe.domain.auth.dto.ResetPasswordResponse
import com.richjun.dearglobe.domain.auth.dto.ChangePasswordRequest
import com.richjun.dearglobe.domain.auth.dto.ChangePasswordResponse
import com.richjun.dearglobe.domain.auth.dto.VerifyTokenRequest
import com.richjun.dearglobe.domain.auth.dto.VerifyTokenResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/signup")
    fun signUp(@Valid @RequestBody request: SignUpRequest): ResponseEntity<TokenResponse> {
        return ResponseEntity.ok(authService.signUp(request))
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<TokenResponse> {
        return ResponseEntity.ok(authService.login(request))
    }

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): ResponseEntity<TokenResponse> {
        return ResponseEntity.ok(authService.refresh(request.refreshToken))
    }

    @PostMapping("/find-email")
    fun findEmail(@Valid @RequestBody request: FindEmailRequest): ResponseEntity<FindEmailResponse> {
        return ResponseEntity.ok(authService.findEmail(request))
    }

    @PostMapping("/reset-password")
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest): ResponseEntity<ResetPasswordResponse> {
        return ResponseEntity.ok(authService.resetPassword(request))
    }

    @PostMapping("/change-password")
    fun changePassword(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<ChangePasswordResponse> {
        return ResponseEntity.ok(authService.changePassword(userDetails.username, request))
    }

    @PostMapping("/verify-token")
    fun verifyToken(@Valid @RequestBody request: VerifyTokenRequest): ResponseEntity<VerifyTokenResponse> {
        return ResponseEntity.ok(authService.verifyToken(request))
    }
} 