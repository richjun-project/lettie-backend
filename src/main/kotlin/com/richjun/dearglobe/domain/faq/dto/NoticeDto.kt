/**
 * 이 파일의 기능은 com.richjun.dearglobe.domain.notice.dto.NoticeDto.kt로 이전되었습니다.
 * 도메인 관심사 분리를 위해 Notice 관련 코드를 notice 패키지로 이동했습니다.
 * 이 파일은 하위 호환성을 위해 유지되며, 향후 버전에서 제거될 예정입니다.
 */

package com.richjun.dearglobe.domain.faq.dto

import com.richjun.dearglobe.domain.notice.NoticeCategory

// 공지사항 생성 요청 DTO
data class CreateNoticeRequest(
    val title: String,
    val content: String,
    val category: NoticeCategory,
    val isImportant: Boolean
)

// 공지사항 수정 요청 DTO
data class UpdateNoticeRequest(
    val title: String,
    val content: String,
    val category: NoticeCategory,
    val isImportant: Boolean
)

// 이 파일의 모든 클래스는 com.richjun.dearglobe.domain.notice.dto 패키지로 이전되었습니다. 