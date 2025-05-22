package com.richjun.dearglobe.domain.notice.dto

import com.richjun.dearglobe.domain.notice.Notice
import com.richjun.dearglobe.domain.notice.NoticeCategory
import java.time.LocalDateTime
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/**
 * 공지사항 생성 요청 DTO
 */
data class NoticeRequest(
    @field:NotBlank(message = "제목은 필수 입력값입니다.")
    @field:Size(max = 100, message = "제목은 최대 100자까지 입력 가능합니다.")
    val title: String,
    
    @field:NotBlank(message = "내용은 필수 입력값입니다.")
    val content: String,
    
    @field:NotNull(message = "카테고리는 필수 입력값입니다.")
    val category: NoticeCategory? = NoticeCategory.ANNOUNCEMENT,
    
    val isImportant: Boolean = false
)

/**
 * 공지사항 응답 DTO
 */
data class NoticeResponse(
    val id: Long,
    val title: String,
    val content: String,
    val category: NoticeCategory?,
    val isImportant: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

/**
 * 공지사항 목록 응답 DTO
 */
data class NoticeListResponse(
    val notices: List<NoticeResponse>,
    val totalCount: Long,
    val hasNext: Boolean
)

/**
 * Notice 엔티티를 NoticeResponse DTO로 변환하는 확장 함수
 */
fun Notice.toResponse(): NoticeResponse = NoticeResponse(
    id = this.id,
    title = this.title,
    content = this.content,
    category = null, // Notice 엔티티에 category 필드가 없으므로 확장 필요
    isImportant = false, // Notice 엔티티에 isImportant 필드가 없으므로 확장 필요
    createdAt = this.createdAt,
    updatedAt = this.updatedAt
) 