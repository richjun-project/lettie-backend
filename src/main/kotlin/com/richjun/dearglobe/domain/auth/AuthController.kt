package com.richjun.dearglobe.domain.auth

import com.richjun.dearglobe.domain.auth.dto.LoginRequest
import com.richjun.dearglobe.domain.auth.dto.RefreshTokenRequest
import com.richjun.dearglobe.domain.auth.dto.SignUpRequest
import com.richjun.dearglobe.domain.auth.dto.TokenResponse
import com.richjun.dearglobe.domain.auth.dto.FindEmailRequest
import com.richjun.dearglobe.domain.auth.dto.FindEmailResponse
import com.richjun.dearglobe.domain.auth.dto.ResetPasswordRequest
import com.richjun.dearglobe.domain.auth.dto.ResetPasswordResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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
} 