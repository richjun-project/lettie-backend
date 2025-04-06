package com.richjun.dearglobe.domain.gem.dto

import com.richjun.dearglobe.domain.gem.GemTransactionType
import java.time.LocalDateTime

// 젬 패키지 응답 DTO
data class GemPackageResponse(
    val id: Long,
    val name: String,
    val amount: Int,
    val price: Int,
    val bonusPercentage: Int,
    val isPopular: Boolean
)

// 젬 구매 요청 DTO
data class GemPurchaseRequest(
    val packageId: Long,
    val paymentId: String
)

// 젬 구매 응답 DTO
data class GemPurchaseResponse(
    val transactionId: Long,
    val amount: Int,
    val newTotal: Int
)

// 젬 보유량 응답 DTO
data class GemBalanceResponse(
    val gems: Int,
    val isFirstPurchase: Boolean
)

// 젬 거래 내역 응답 DTO
data class GemTransactionResponse(
    val id: Long,
    val amount: Int,
    val type: GemTransactionType,
    val createdAt: LocalDateTime
)

// 젬 사용 요청 DTO
data class GemUsageRequest(
    val amount: Int,
    val purpose: String
)

// 젬 사용 응답 DTO
data class GemUsageResponse(
    val success: Boolean,
    val newBalance: Int
)

// 편지 열기 통계 응답 DTO
data class LetterOpeningStatsResponse(
    val freeOpensLeft: Int,
    val totalFreeOpensPerDay: Int,
    val gems: Int,
    val gemsRequiredPerOpen: Int,
    val watchedAdToday: Boolean
)

// 편지 열기 요청 DTO
data class OpenLetterRequest(
    val letterId: Long,
    val openMethod: OpenMethod
)

// 편지 열기 응답 DTO
data class OpenLetterResponse(
    val success: Boolean,
    val method: OpenMethod,
    val newFreeOpensLeft: Int?,
    val newGemBalance: Int?
)

// 편지 열기 방법 열거형
enum class OpenMethod {
    FREE,
    GEM,
    AD
} 