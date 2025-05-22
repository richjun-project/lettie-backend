package com.richjun.dearglobe.domain.conversation.block

import com.richjun.dearglobe.domain.user.block.BlockReasonRequest
import jakarta.validation.constraints.NotNull

/**
 * 대화 차단 요청 DTO
 */
data class BlockConversationRequest(
    val conversationId: Long,
    
    @field:NotNull(message = "차단 사유는 필수입니다")
    val blockReason: BlockReasonRequest
) 