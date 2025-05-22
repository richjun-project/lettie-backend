package com.richjun.dearglobe.domain.user.block

import java.time.LocalDateTime

/**
 * 차단된 사용자 응답 DTO
 */
data class BlockedUserResponse(
    val id: Long,
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val reasonType: BlockReasonType?,
    val reason: String?,
    val blockedAt: LocalDateTime
) 