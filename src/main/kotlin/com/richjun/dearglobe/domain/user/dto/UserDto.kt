package com.richjun.dearglobe.domain.user.dto

import com.richjun.dearglobe.domain.user.Gender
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
    val email: String,
    val nickname: String,
    val gender: Gender?,
    val age: Int?,
    val bio: String?,
    val profileImageUrl: String?,
    val interests: Set<String>
) 