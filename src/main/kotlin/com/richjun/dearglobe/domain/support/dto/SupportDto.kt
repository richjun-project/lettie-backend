package com.richjun.dearglobe.domain.support.dto

import com.richjun.dearglobe.domain.support.FaqCategory
import com.richjun.dearglobe.domain.support.NoticeCategory
import java.time.LocalDateTime

// 공지사항 응답 DTO
data class NoticeResponse(
    val id: Long,
    val title: String,
    val content: String,
    val category: NoticeCategory,
    val isImportant: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

// 공지사항 목록 응답 DTO
data class NoticeListResponse(
    val notices: List<NoticeResponse>
)

// FAQ 응답 DTO
data class FaqResponse(
    val id: Long,
    val question: String,
    val answer: String,
    val category: FaqCategory
)

// FAQ 카테고리별 응답 DTO
data class FaqCategoryResponse(
    val category: FaqCategory,
    val faqs: List<FaqResponse>
)

// FAQ 목록 응답 DTO
data class FaqListResponse(
    val categories: List<FaqCategoryResponse>
)

// 문의하기 요청 DTO
data class InquiryRequest(
    val title: String,
    val content: String,
    val email: String?,
    val category: String
)

// 문의하기 응답 DTO
data class InquiryResponse(
    val success: Boolean,
    val inquiryId: String?
)

// 앱 버전 정보 응답 DTO
data class AppVersionResponse(
    val version: String,
    val buildNumber: String,
    val minRequiredVersion: String,
    val hasUpdate: Boolean
) 