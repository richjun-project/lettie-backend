package com.richjun.dearglobe.domain.user.block

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

/**
 * 차단 사유 요청 DTO
 */
data class BlockReasonRequest(
    @field:NotNull(message = "차단 사유 유형은 필수입니다")
    val reasonType: BlockReasonType,

    @field:NotBlank(message = "상세 사유는 필수입니다")
    val detailReason: String
) 