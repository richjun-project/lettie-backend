package com.richjun.dearglobe.domain.letter.dto

import com.richjun.dearglobe.domain.letter.LetterType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class LetterV2Response(
    val id: Long,
    val userId: Long,
    val title: String,
    val content: String,
    val letterType: LetterType,
    val imageUrl: String?,
    val from: String,
    val countryCode: String,
    val occupation: String,
    val tags: Set<String>,
    val exchangeCount: Int,
    val gender: String,
    val age: Int,
    val profileImage: String?,
    val createdAt: LocalDateTime,
    val isAlreadyOpened: Boolean = false,
    val isMyLetter: Boolean = false,
    val conversationId: Long? = null,
)

data class LetterV2DetailResponse(
    val id: Long,
    val userId: Long,
    val title: String,
    val content: String,
    val letterType: LetterType,
    val imageUrl: String?,
    val from: String,
    val countryCode: String,
    val occupation: String,
    val tags: Set<String>,
    val exchangeCount: Int,
    val gender: String,
    val age: Int,
    val profileImage: String?,
    val createdAt: LocalDateTime,
    val conversationId: Long? = null
)

data class CreateLetterV2Request(
    @field:NotBlank(message = "제목은 필수입니다")
    @field:Size(max = 100, message = "제목은 100자 이내로 작성해주세요")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    @field:Size(max = 5000, message = "내용은 5000자 이내로 작성해주세요")
    val content: String,

    @field:NotNull(message = "편지 타입은 필수입니다")
    val letterType: LetterType = LetterType.TEXT,

    val imageUrl: String? = null,

    @field:NotEmpty(message = "태그는 최소 1개 이상 입력해주세요")
    @field:Size(max = 10, message = "태그는 최대 10개까지 입력 가능합니다")
    val tags: Set<String>,

    @field:NotNull(message = "공개 여부는 필수입니다")
    val isPublic: Boolean = true
)

data class UpdateLetterV2Request(
    @field:NotBlank(message = "제목은 필수입니다")
    @field:Size(max = 100, message = "제목은 100자 이내로 작성해주세요")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    @field:Size(max = 5000, message = "내용은 5000자 이내로 작성해주세요")
    val content: String,

    @field:NotNull(message = "편지 타입은 필수입니다")
    val letterType: LetterType,

    val imageUrl: String? = null,

    @field:NotEmpty(message = "태그는 최소 1개 이상 입력해주세요")
    @field:Size(max = 10, message = "태그는 최대 10개까지 입력 가능합니다")
    val tags: Set<String>,

    @field:NotNull(message = "공개 여부는 필수입니다")
    val isPublic: Boolean
)

data class LetterV2SearchRequest(
    val countryCode: String = "ALL",
    val gender: String? = null,
    val sortBy: String = "newest",
    val userEmail: String? = null,
    val letterType: LetterType? = null
)

data class ReplyLetterV2Request(
    @field:NotBlank(message = "제목은 필수입니다")
    @field:Size(max = 100, message = "제목은 100자 이내로 작성해주세요")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    @field:Size(max = 5000, message = "내용은 5000자 이내로 작성해주세요")
    val content: String,

    @field:NotNull(message = "편지 타입은 필수입니다")
    val letterType: LetterType = LetterType.TEXT,

    val imageUrl: String? = null
) 