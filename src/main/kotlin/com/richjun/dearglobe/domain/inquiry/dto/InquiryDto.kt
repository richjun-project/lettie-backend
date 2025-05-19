package com.richjun.dearglobe.domain.inquiry.dto

import com.richjun.dearglobe.domain.inquiry.InquiryCategory
import com.richjun.dearglobe.domain.inquiry.InquiryStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class InquiryResponse(
    val id: Long,
    val userId: Long,
    val title: String,
    val content: String,
    val category: InquiryCategory,
    val status: InquiryStatus,
    val answer: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class InquiryListResponse(
    val inquiries: List<InquiryResponse>
)

data class CreateInquiryRequest(
    @field:NotBlank(message = "제목은 필수입니다")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    val content: String,

    @field:NotNull(message = "카테고리는 필수입니다")
    val category: InquiryCategory
)

data class UpdateInquiryRequest(
    @field:NotBlank(message = "제목은 필수입니다")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    val content: String,

    @field:NotNull(message = "카테고리는 필수입니다")
    val category: InquiryCategory
)

data class AnswerInquiryRequest(
    @field:NotBlank(message = "답변 내용은 필수입니다")
    val answer: String,

    @field:NotNull(message = "상태는 필수입니다")
    val status: InquiryStatus
) 