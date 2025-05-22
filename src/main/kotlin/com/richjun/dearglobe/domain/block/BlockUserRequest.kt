package com.richjun.dearglobe.domain.user.block

import jakarta.validation.constraints.NotNull

/**
 * 사용자 차단 요청 DTO
 */
data class BlockUserRequest(
    val userId: Long,
    
    @field:NotNull
    val blockReason: BlockReasonRequest
) 