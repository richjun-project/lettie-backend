package com.richjun.dearglobe.domain.support.dto

import com.richjun.dearglobe.domain.support.NoticeCategory
import java.time.LocalDateTime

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