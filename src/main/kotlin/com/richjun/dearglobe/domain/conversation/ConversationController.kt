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


    @DeleteMapping("/{conversationId}")
    fun deleteConversation(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable conversationId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(conversationService.deleteConversation(userDetails.getEmail(), conversationId))
    }


    @GetMapping("/direct/{id}")
    fun getConversationById(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long
    ): ResponseEntity<ConversationDetailResponse> {
        return ResponseEntity.ok(conversationService.getConversationById(userDetails.getEmail(), id))
    }
} 