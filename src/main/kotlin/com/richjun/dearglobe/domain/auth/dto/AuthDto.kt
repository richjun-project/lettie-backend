package com.richjun.dearglobe.domain.auth.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class SignUpRequest(
    @field:NotBlank(message = "이메일은 필수입니다.")
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    @field:Size(min = 8, max = 20, message = "비밀번호는 8자 이상 20자 이하여야 합니다.")
    @field:Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$",
        message = "비밀번호는 8자 이상이며, 영문자, 숫자, 특수문자(@$!%*#?&)를 포함해야 합니다."
    )
    val password: String,

    @field:NotBlank(message = "닉네임은 필수입니다.")
    @field:Size(min = 2, max = 10, message = "닉네임은 2자 이상 10자 이하여야 합니다.")
    val nickname: String,

    @field:NotBlank(message = "국가번호는 필수입니다.")
    @field:Pattern(
        regexp = "^\\+[1-9]\\d{0,2}$",
        message = "올바른 국가번호 형식이 아닙니다. (예: +82)"
    )
    val countryCode: String,

    @field:NotBlank(message = "전화번호는 필수입니다.")
    @field:Pattern(
        regexp = "^[0-9]{9,11}$",
        message = "올바른 전화번호 형식이 아닙니다. (9-11자리 숫자)"
    )
    val phoneNumber: String
)

data class LoginRequest(
    @field:NotBlank(message = "이메일은 필수입니다.")
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    val email: String,

    @field:NotBlank(message = "비밀번호는 필수입니다.")
    val password: String
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String
)

data class loginResponse(
    val accessToken: String,
    val refreshToken: String,
    val isProfileCreated: Boolean
)


data class RefreshTokenRequest(
    @field:NotBlank(message = "리프레시 토큰은 필수입니다.")
    val refreshToken: String
)

data class FindEmailRequest(
    @field:NotBlank(message = "국가번호는 필수입니다.")
    @field:Pattern(
        regexp = "^\\+[1-9]\\d{0,2}$",
        message = "올바른 국가번호 형식이 아닙니다. (예: +82)"
    )
    val countryCode: String,

    @field:NotBlank(message = "전화번호는 필수입니다.")
    @field:Pattern(
        regexp = "^[0-9]{9,11}$",
        message = "올바른 전화번호 형식이 아닙니다. (9-11자리 숫자)"
    )
    val phoneNumber: String
)


data class FindEmailResponse(
    val email: String,
    val maskedEmail: String
)

data class ResetPasswordRequest(
    @field:NotBlank(message = "이메일은 필수입니다.")
    @field:Email(message = "올바른 이메일 형식이 아닙니다.")
    val email: String
)

data class ResetPasswordResponse(
    val message: String = "임시 비밀번호가 이메일로 전송되었습니다."
)

data class ChangePasswordRequest(
    @field:NotBlank(message = "현재 비밀번호를 입력해주세요.")
    val currentPassword: String,

    @field:NotBlank(message = "새로운 비밀번호를 입력해주세요.")
    @field:Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$",
        message = "비밀번호는 8자 이상이며, 영문자, 숫자, 특수문자를 포함해야 합니다."
    )
    val newPassword: String,

    @field:NotBlank(message = "새로운 비밀번호 확인을 입력해주세요.")
    val newPasswordConfirm: String
)

data class ChangePasswordResponse(
    val message: String = "비밀번호가 성공적으로 변경되었습니다."
)

data class VerifyTokenRequest(
    @field:NotBlank(message = "토큰은 필수입니다.")
    val token: String
)

data class VerifyTokenResponse(
    val isValid: Boolean,
    val email: String? = null,
    val message: String? = null
) 