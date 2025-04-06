package com.richjun.dearglobe.domain.user.dto

import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.Gender
import java.time.LocalDateTime
import jakarta.validation.constraints.*

data class UpdateProfileRequest(
    @field:NotNull(message = "성별을 선택해주세요.")
    val gender: Gender,

    @field:NotNull(message = "나이를 입력해주세요.")
    @field:Min(value = 14, message = "14세 이상만 가입할 수 있습니다.")
    @field:Max(value = 120, message = "올바른 나이를 입력해주세요.")
    val age: Int,

    @field:Size(max = 500, message = "소개글은 500자를 초과할 수 없습니다.")
    val bio: String?,

    val profileImageUrl: String?,

    @field:NotEmpty(message = "최소 하나의 관심사를 선택해주세요.")
    @field:Size(max = 10, message = "관심사는 최대 10개까지 선택할 수 있습니다.")
    val interests: Set<String>
)

data class UpdateProfileResponse(
    val message: String = "프로필이 성공적으로 업데이트되었습니다."
)

data class ProfileResponse(
    val id: Long,
    val email: String,
    val nickname: String,
    val gender: String?,
    val age: Int?,
    val country: String?,
    val countryFlag: String?,
    val languages: List<String>,
    val occupation: String?,
    val interests: List<String>,
    val profileImageUrl: String?,
    val gemCount: Int
)

data class ProfileUpdateRequest(
    val nickname: String,
    val gender: String?,
    val age: Int?,
    val country: String?,
    val countryFlag: String?,
    val languages: List<String>,
    val occupation: String?,
    val interests: List<String>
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