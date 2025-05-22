package com.richjun.dearglobe.domain.user.block

/**
 * 사용자 차단/해제 응답 DTO
 */
data class BlockResponse(
    val conversationId: Long,
    val isBlocked: Boolean,
    val message: String
) 