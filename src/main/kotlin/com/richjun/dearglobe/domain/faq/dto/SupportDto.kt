/**
 * 이 파일은 도메인 관심사 분리를 위해 리팩토링되었습니다.
 * - Notice 관련 DTO는 com.richjun.dearglobe.domain.notice.dto 패키지로 이동
 * - Inquiry 관련 DTO는 com.richjun.dearglobe.domain.inquiry.dto 패키지로 이동
 * - FAQ 관련 DTO만 이 패키지에 남겨둠
 */

package com.richjun.dearglobe.domain.faq.dto

import com.richjun.dearglobe.domain.faq.FaqCategory
import java.time.LocalDateTime

/**
 * FAQ 응답 DTO
 */
data class FaqResponse(
    val id: Long,
    val question: String,
    val answer: String,
    val category: FaqCategory
)

/**
 * FAQ 카테고리별 응답 DTO
 */
data class FaqCategoryResponse(
    val category: FaqCategory,
    val faqs: List<FaqResponse>
)

/**
 * FAQ 목록 응답 DTO
 */
data class FaqListResponse(
    val categories: List<FaqCategoryResponse>
)

/**
 * FAQ 생성 요청 DTO
 */
data class CreateFaqRequest(
    val question: String,
    val answer: String,
    val category: FaqCategory
)

/**
 * FAQ 수정 요청 DTO
 */
data class UpdateFaqRequest(
    val question: String,
    val answer: String,
    val category: FaqCategory
)

/**
 * 앱 버전 정보 응답 DTO - 이 클래스는 추후 appversion 패키지로 이동 권장
 */
data class AppVersionResponse(
    val version: String,
    val buildNumber: String,
    val minRequiredVersion: String,
    val hasUpdate: Boolean
) 