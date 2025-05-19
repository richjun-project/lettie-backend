package com.richjun.dearglobe.domain.notice.dto

import com.richjun.dearglobe.domain.notice.NoticeCategory
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class NoticeResponse(
    val id: Long,
    val title: String,
    val content: String,
    val category: NoticeCategory,
    val isImportant: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class NoticeListResponse(
    val notices: List<NoticeResponse>
)

data class CreateNoticeRequest(
    @field:NotBlank(message = "제목은 필수입니다")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    val content: String,

    @field:NotNull(message = "카테고리는 필수입니다")
    val category: NoticeCategory,

    val isImportant: Boolean = false
)

data class UpdateNoticeRequest(
    @field:NotBlank(message = "제목은 필수입니다")
    val title: String,

    @field:NotBlank(message = "내용은 필수입니다")
    val content: String,

    @field:NotNull(message = "카테고리는 필수입니다")
    val category: NoticeCategory,

    val isImportant: Boolean = false,
    val isActive: Boolean = true
) 