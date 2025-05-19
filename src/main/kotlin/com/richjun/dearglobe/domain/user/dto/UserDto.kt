package com.richjun.dearglobe.domain.user.dto

import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.Gender
import java.time.LocalDateTime
import jakarta.validation.constraints.*

data class ProfileResponse(
    val id: Long,
    val email: String,
    val nickname: String,
    val gender: String?,
    val age: Int?,
    val bio: String?,
    val occupation: String?,
    val interests: List<String>,
    val characters: List<String>,
    val profileImageUrl: String?,
    val gemCount: Int
)

data class ProfileCreateStatusResponse(
    val isProfileCreated: Boolean
)

data class ProfileCreateResponse(
    val gender: Gender?,
    val age: Int?,
    val bio: String?,
    val occupation: String?,
    val profileImageUrl: String?,
    val interests: Set<String>,
    val characters: Set<String>,
)


data class ProfileCreateRequest(
    val gender: String?,
    val age: Int?,
    val bio: String?,
    val occupation: String?,
    val profileImageUrl: String?,
    val interests: Set<String>,
    val characters: Set<String>
)

data class ProfileUpdateRequest(
    val nickname: String,
    val gender: String?,
    val age: Int?,
    val bio : String?,
    val occupation: String?,
    val interests: List<String>,
    val characters: Set<String>,
    val profileImageUrl: String?
)

data class InterestResponse(
    val interests: List<String>
)

data class BlockedUserResponse(
    val id: Long,
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val reason: String?,
    val blockedAt: LocalDateTime
)

data class NotificationSettingsResponse(
    val newLetterNotification: Boolean,
    val contactExchangeNotification: Boolean,
    val systemNotification: Boolean
)

data class NotificationSettingsUpdateRequest(
    val newLetterNotification: Boolean,
    val contactExchangeNotification: Boolean,
    val systemNotification: Boolean
)

data class LanguageSettingsResponse(
    val language: String
)

data class LanguageSettingsUpdateRequest(
    val language: String
)

data class ProfileUpdateResponse(
    val success: Boolean,
    val message: String,
    val profile: ProfileResponse
)

data class FcmTokenRequest(
    val fcmToken: String
)

data class FcmTokenResponse(
    val success: Boolean,
    val message: String
)

data class DeleteAccountRequest(
    @field:NotBlank(message = "비밀번호는 필수입니다")
    val password: String
)

data class DeleteAccountResponse(
    val success: Boolean,
    val message: String
) 