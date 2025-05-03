package com.richjun.dearglobe.domain.user

import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/blocked-users")
class BlockedUserController(
    private val blockedUserService: BlockedUserService
) {

    @GetMapping
    fun getBlockedUsers(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<BlockedUserResponse>> {
        return ResponseEntity.ok(blockedUserService.getBlockedUsers(userDetails.getEmail()))
    }

    @DeleteMapping("/{userId}")
    fun unblockUser(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable userId: Long
    ): ResponseEntity<Void> {
        blockedUserService.unblockUser(userDetails.getEmail(), userId)
        return ResponseEntity.ok().build()
    }
} 