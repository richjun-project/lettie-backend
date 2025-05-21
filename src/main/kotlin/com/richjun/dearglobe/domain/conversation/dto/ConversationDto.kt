package com.richjun.dearglobe.domain.conversation.dto

import com.richjun.dearglobe.domain.conversation.ContactExchangeStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

// 대화 목록 응답 DTO
data class ConversationResponse(
    val id: Long,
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

// 대화 차단 요청 DTO
data class BlockConversationRequest(
    val conversationId: Long,
    @field:NotNull(message = "차단 사유는 필수입니다")
    val blockReason: BlockReasonRequest
)

// 차단 사유 유형
enum class BlockReasonType {
    INAPPROPRIATE_CONTENT,    // 부적절한 내용
    HARASSMENT,              // 괴롭힘
    SPAM,                    // 스팸
    SCAM,                    // 사기
    HATE_SPEECH,             // 혐오 발언
    OTHER                    // 기타
}

// 대화 차단 사유 요청 DTO
data class BlockReasonRequest(
    @field:NotNull(message = "차단 사유 유형은 필수입니다")
    val reasonType: BlockReasonType,

    @field:NotBlank(message = "상세 사유는 필수입니다")
    val detailReason: String
)

// 신고 사유 유형
enum class ReportReasonType {
    INAPPROPRIATE_CONTENT,    // 부적절한 내용
    HARASSMENT,              // 괴롭힘
    SPAM,                    // 스팸
    SCAM,                    // 사기
    HATE_SPEECH,             // 혐오 발언
    PERSONAL_INFO,           // 개인정보 유출
    OTHER                    // 기타
}

// 대화 신고 사유 요청 DTO
data class ReportReasonRequest(
    @field:NotNull(message = "신고 사유 유형은 필수입니다")
    val reasonType: ReportReasonType,

    @field:NotBlank(message = "상세 사유는 필수입니다")
    val detailReason: String
)

// 대화 차단/삭제 응답 DTO
data class BlockResponse(
    val conversationId: Long,
    val isBlocked: Boolean,
    val message: String
)

// 대화 신고 요청 DTO
data class ReportUserRequest(
    val userId: Long,
    @field:NotNull(message = "신고 사유 유형은 필수입니다")
    val reasonType: ReportReasonType,

    @field:NotBlank(message = "상세 사유는 필수입니다")
    val detailReason: String
) 