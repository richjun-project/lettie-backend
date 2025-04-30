package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.conversation.dto.BlockConversationRequest
import com.richjun.dearglobe.domain.conversation.dto.ContactExchangeActionRequest
import com.richjun.dearglobe.domain.conversation.dto.ContactExchangeRequest
import com.richjun.dearglobe.domain.conversation.dto.ContactExchangeResponse
import com.richjun.dearglobe.domain.conversation.dto.ContactExchangeStatusResponse
import com.richjun.dearglobe.domain.conversation.dto.ConversationDetailResponse
import com.richjun.dearglobe.domain.conversation.dto.ConversationResponse
import com.richjun.dearglobe.domain.conversation.dto.ReportUserRequest
import com.richjun.dearglobe.domain.user.BlockedUserService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/conversations")
class ConversationController(
    private val conversationService: ConversationService,
    private val blockedUserService: BlockedUserService
) {

    @GetMapping
    fun getConversations(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<List<ConversationResponse>> {
        return ResponseEntity.ok(conversationService.getConversations(userDetails.username))
    }

    @GetMapping("/{conversationId}")
    fun getConversationDetail(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<ConversationDetailResponse> {
        return ResponseEntity.ok(conversationService.getConversationDetail(userDetails.username, conversationId))
    }

    @PostMapping("/contact-exchange")
    fun requestContactExchange(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ContactExchangeRequest
    ): ResponseEntity<ContactExchangeStatusResponse> {
        return ResponseEntity.ok(conversationService.requestContactExchange(userDetails.username, request))
    }

    @PostMapping("/contact-exchange/action")
    fun handleContactExchangeAction(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ContactExchangeActionRequest
    ): ResponseEntity<ContactExchangeStatusResponse> {
        return ResponseEntity.ok(conversationService.handleContactExchangeAction(userDetails.username, request))
    }

    @GetMapping("/{conversationId}/contact-info")
    fun getContactInfo(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<ContactExchangeResponse> {
        return ResponseEntity.ok(conversationService.getContactExchangeInfo(userDetails.username, conversationId))
    }

    @PostMapping("/block")
    fun blockUser(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: BlockConversationRequest
    ): ResponseEntity<Void> {
        conversationService.blockUser(userDetails.username, request)
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{conversationId}/block")
    fun unblockUser(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<Void> {
        conversationService.unblockUser(userDetails.username, conversationId)
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{conversationId}")
    fun deleteConversation(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<Void> {
        conversationService.deleteConversation(userDetails.username, conversationId)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/report")
    fun reportUser(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ReportUserRequest
    ): ResponseEntity<Void> {
        // 여기서는 간단히 성공 응답만 반환 (실제 구현은 추가 필요)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/direct/{id}")
    fun getConversationById(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long
    ): ResponseEntity<ConversationDetailResponse> {
        return ResponseEntity.ok(conversationService.getConversationById(userDetails.username, id))
    }
} 