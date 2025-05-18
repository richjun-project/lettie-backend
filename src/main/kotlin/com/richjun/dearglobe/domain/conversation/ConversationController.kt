package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.conversation.dto.*
import com.richjun.dearglobe.domain.report.ReportResponse
import com.richjun.dearglobe.domain.user.BlockedUserService
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/conversations")
class ConversationController(
    private val conversationService: ConversationService,
    private val blockedUserService: BlockedUserService
) {

    @GetMapping
    fun getConversations(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<ConversationResponse>> {
        return ResponseEntity.ok(conversationService.getConversations(userDetails.getEmail()))
    }

    @GetMapping("/{conversationId}")
    fun getConversationDetail(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<ConversationDetailResponse> {
        return ResponseEntity.ok(conversationService.getConversationDetail(userDetails.getEmail(), conversationId))
    }

    @PostMapping("/contact-exchange")
    fun requestContactExchange(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: ContactExchangeRequest
    ): ResponseEntity<ContactExchangeStatusResponse> {
        return ResponseEntity.ok(conversationService.requestContactExchange(userDetails.getEmail(), request))
    }

    @PostMapping("/contact-exchange/action")
    fun handleContactExchangeAction(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: ContactExchangeActionRequest
    ): ResponseEntity<ContactExchangeStatusResponse> {
        return ResponseEntity.ok(conversationService.handleContactExchangeAction(userDetails.getEmail(), request))
    }

    @GetMapping("/{conversationId}/contact-info")
    fun getContactInfo(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<ContactExchangeResponse> {
        return ResponseEntity.ok(conversationService.getContactExchangeInfo(userDetails.getEmail(), conversationId))
    }

    @PostMapping("/{conversationId}/block")
    fun blockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long,
        @Valid @RequestBody request: BlockReasonRequest
    ): ResponseEntity<BlockResponse> {
        // 차단 요청 생성
        val blockRequest = BlockConversationRequest(conversationId, request)
        
        return ResponseEntity.ok(conversationService.blockUser(userDetails.getEmail(), blockRequest))
    }

    @DeleteMapping("/{conversationId}/block")
    fun unblockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(conversationService.unblockUser(userDetails.getEmail(), conversationId))
    }

    @DeleteMapping("/{conversationId}")
    fun deleteConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(conversationService.deleteConversation(userDetails.getEmail(), conversationId))
    }

    @PostMapping("/{conversationId}/report")
    fun reportConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long,
        @Valid @RequestBody request: ReportReasonRequest
    ): ResponseEntity<ReportResponse> {
        // 대화 상세 정보를 통해 파트너 ID 가져오기
        val conversation = conversationService.getConversationDetail(userDetails.getEmail(), conversationId)
        
        // 신고 요청 생성
        val reportRequest = ReportUserRequest(
            userId = conversation.partnerId,
            reasonType = request.reasonType,
            detailReason = request.detailReason
        )
        
        // 신고 처리 및 결과 반환
        val result = blockedUserService.reportUser(userDetails.getEmail(), reportRequest)
        return ResponseEntity.ok(result)
    }

    @GetMapping("/direct/{id}")
    fun getConversationById(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long
    ): ResponseEntity<ConversationDetailResponse> {
        return ResponseEntity.ok(conversationService.getConversationById(userDetails.getEmail(), id))
    }
} 