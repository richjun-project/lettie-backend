package com.richjun.dearglobe.domain.conversation.dto

import com.richjun.dearglobe.domain.conversation.ContactExchangeStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

// 대화 목록 응답 DTO
data class ConversationResponse(
    val id: Long,
    val userId: Long,
    val partnerId: Long,
    val partnerName: String,
    val partnerGender: String,
    val partnerAge: Int?,
    val partnerCountryCode: String,
    val partnerOccupation: String,
    val partnerProfileImage: String?,
    val lastLetterTitle: String,
    val lastLetterDate: LocalDateTime,
    val exchangeCount: Int,
    val contactExchangeStatus: ContactExchangeStatus,
    val requesterId: Long?,
    val isBlocked: Boolean
)

// 특정 대화 상세 응답 DTO
data class ConversationDetailResponse(
    val id: Long,
    val userId : Long,
    val partnerId: Long,
    val partnerName: String,
    val partnerGender: String,
    val partnerAge: Int?,
    val partnerCountryCode: String,
    val partnerOccupation: String,
    val partnerProfileImage: String?,
    val letters: List<ConversationLetterResponse>,
    val exchangeCount: Int,
    val contactExchangeStatus: ContactExchangeStatus,
    val requesterId: Long?,
    val isBlocked: Boolean
)

// 대화 내의 편지 응답 DTO
data class ConversationLetterResponse(
    val id: Long,
    val title: String,
    val content: String,
    val senderId: Long,
    val senderName: String,
    val createdAt: LocalDateTime
)

// 연락처 교환 요청 DTO
data class ContactExchangeRequest(
    val conversationId: Long,
    val email: String?,
    val messenger: String?,
    val message: String?
)

// 연락처 교환 응답 DTO
data class ContactExchangeResponse(
    val contactExchangeStatus: ContactExchangeStatus,
    val partnerEmail: String?,
    val partnerMessenger: String?,
    val partnerMessage: String?,
    val myEmail: String?,
    val myMessenger: String?,
    val myMessage: String?
)

// 연락처 교환 상태 응답 DTO
data class ContactExchangeStatusResponse(
    val conversationId: Long,
    val requesterId: Long?,
    val status: ContactExchangeStatus
)

// 연락처 교환 요청 응답 DTO (수락/거절)
data class ContactExchangeActionRequest(
    val conversationId: Long,
    val action: ContactExchangeAction,
    val email: String? = null,
    val messenger: String? = null,
    val message: String? = null
)

// 연락처 교환 요청 응답 타입
enum class ContactExchangeAction {
    ACCEPT,
    REJECT
} 