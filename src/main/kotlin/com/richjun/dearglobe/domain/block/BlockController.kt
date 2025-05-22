package com.richjun.dearglobe.domain.user.block

import com.richjun.dearglobe.domain.conversation.ConversationService
import com.richjun.dearglobe.domain.report.ReportResponse
import com.richjun.dearglobe.domain.report.ReportReasonRequest
import com.richjun.dearglobe.domain.report.ReportUserRequest
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/users")
class BlockController(
    private val blockedUserService: BlockedUserService,
) {

    /**
     * 차단된 사용자 목록 조회
     */
    @GetMapping("/blocked")
    fun getBlockedUsers(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<BlockedUserResponse>> {
        return ResponseEntity.ok(blockedUserService.getBlockedUsers(userDetails.getEmail()))
    }

    /**
     * 사용자 차단하기
     */
    @PostMapping("/block/{userId}")
    fun blockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long,
        @Valid @RequestBody request: BlockReasonRequest
    ): ResponseEntity<BlockResponse> {
        // 차단 요청 생성
        val blockRequest = BlockUserRequest(
            userId = userId,
            blockReason = request
        )
        
        // 사용자 차단 처리
        return ResponseEntity.ok(blockedUserService.blockUser(userDetails.getEmail(), blockRequest))
    }

    /**
     * 사용자 차단 해제하기
     */
    @DeleteMapping("/block/{userId}")
    fun unblockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long
    ): ResponseEntity<BlockResponse> {
        return ResponseEntity.ok(blockedUserService.unblockUser(userDetails.getEmail(), userId))
    }
    
    /**
     * 사용자 신고하기
     */
    @PostMapping("/report/{userId}")
    fun reportUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long,
        @Valid @RequestBody request: ReportReasonRequest
    ): ResponseEntity<ReportResponse> {
        // 신고 요청 생성
        val reportRequest = ReportUserRequest(
            userId = userId,
            reasonType = request.reasonType,
            detailReason = request.detailReason
        )
        
        // 신고 처리
        return ResponseEntity.ok(blockedUserService.reportUser(userDetails.getEmail(), reportRequest))
    }
} 