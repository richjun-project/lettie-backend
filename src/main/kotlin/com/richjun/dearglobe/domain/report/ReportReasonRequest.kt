package com.richjun.dearglobe.domain.report

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

/**
 * 신고 사유 요청 DTO
 */
data class ReportReasonRequest(
    @field:NotNull(message = "신고 사유 유형은 필수입니다")
    val reasonType: ReportReasonType,

    @field:NotBlank(message = "상세 사유는 필수입니다")
    val detailReason: String
) 