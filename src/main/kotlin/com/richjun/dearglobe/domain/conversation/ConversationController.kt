package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.conversation.dto.*
import com.richjun.dearglobe.domain.report.ReportResponse
import com.richjun.dearglobe.domain.report.ReportReasonRequest
import com.richjun.dearglobe.domain.report.ReportUserRequest
import com.richjun.dearglobe.domain.user.CustomUserDetails
import com.richjun.dearglobe.domain.user.block.BlockResponse
import com.richjun.dearglobe.domain.user.block.BlockUserRequest
import com.richjun.dearglobe.domain.user.block.BlockedUserService
import com.richjun.dearglobe.domain.user.block.BlockReasonRequest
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

    /**
     * 사용자 차단하기 (새로운 엔드포인트)
     * @see com.richjun.dearglobe.domain.user.block.BlockController#blockUser
     */
    @PostMapping("/block/user/{userId}")
    fun blockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long,
        @Valid @RequestBody request: BlockReasonRequest
    ): ResponseEntity<BlockResponse> {
        // 차단 요청 생성 - 직접 userId를 사용
        val blockRequest = BlockUserRequest(
            userId = userId,
            blockReason = request
        )
        
        // 사용자 차단 처리
        return ResponseEntity.ok(blockedUserService.blockUser(userDetails.getEmail(), blockRequest))
    }

    /**
     * 사용자 차단 해제하기 (새로운 엔드포인트)
     * @see com.richjun.dearglobe.domain.user.block.BlockController#unblockUser
     */
    @DeleteMapping("/block/user/{userId}")
    fun unblockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(blockedUserService.unblockUser(userDetails.getEmail(), userId))
    }

    /**
     * 대화 차단하기 (대화 ID 기준) - Deprecated
     * 대신 /api/v1/users/block/{userId}를 사용하세요
     */
    @PostMapping("/{conversationId}/block")
    @Deprecated("대신 /api/v1/users/block/{userId}를 사용하세요")
    fun blockConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long,
        @Valid @RequestBody request: BlockReasonRequest
    ): ResponseEntity<BlockResponse> {
        // 대화 상세 정보를 통해 상대방 ID 가져오기
        val conversation = conversationService.getConversationDetail(userDetails.getEmail(), conversationId)
        val partnerId = conversation.partnerId
        
        // 차단 요청 생성 - 상대방 userId를 기준으로 차단
        val blockRequest = BlockUserRequest(
            userId = partnerId,
            blockReason = request
        )
        
        // 사용자 차단 처리
        val response = blockedUserService.blockUser(userDetails.getEmail(), blockRequest)
        
        // 대화도 차단 상태로 표시 (UI 표시용)
        conversationService.markConversationAsBlocked(userDetails.getEmail(), conversationId)
        
        return ResponseEntity.ok(response)
    }

    /**
     * 대화 차단 해제하기 (대화 ID 기준) - Deprecated
     * 대신 /api/v1/users/block/{userId}를 사용하세요
     */
    @DeleteMapping("/{conversationId}/block")
    @Deprecated("대신 /api/v1/users/block/{userId}를 사용하세요")
    fun unblockConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<BlockResponse> {
        // 대화 상세 정보를 통해 상대방 ID 가져오기
        val conversation = conversationService.getConversationDetail(userDetails.getEmail(), conversationId)
        val partnerId = conversation.partnerId
        
        // 사용자 차단 해제 처리
        val response = blockedUserService.unblockUser(userDetails.getEmail(), partnerId)
        
        // 대화의 차단 상태도 해제
        conversationService.markConversationAsUnblocked(userDetails.getEmail(), conversationId)
        
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{conversationId}")
    fun deleteConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(conversationService.deleteConversation(userDetails.getEmail(), conversationId))
    }

    /**
     * 대화 신고하기 - 대화 ID를 통해 상대방을 신고
     */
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