package com.richjun.dearglobe.domain.gem

import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "gem_transactions",
    indexes = [
        Index(name = "idx_gem_transaction_user_created", columnList = "user_id, createdAt")
    ]
)
class GemTransaction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @Column(nullable = false)
    val amount: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: GemTransactionType,

    @Column(nullable = true)
    val paymentId: String? = null,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class GemTransactionType {
    PURCHASE,      // 구매
    USAGE,         // 사용
    REWARD,        // 보상
    REFUND         // 환불
}

@Entity
@Table(
    name = "gem_packages",
    indexes = [
        Index(name = "idx_gem_package_active_popular", columnList = "isActive, isPopular")
    ]
)
class GemPackage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val name: String,

    @Column(nullable = false)
    val amount: Int,

    @Column(nullable = false)
    val price: Int,

    @Column(nullable = false)
    val bonusPercentage: Int = 0,

    @Column(nullable = false)
    val isPopular: Boolean = false,

    @Column(nullable = false)
    val isActive: Boolean = true
)

@Entity
@Table(
    name = "letter_opening_stats",
    indexes = [
        Index(name = "idx_letter_opening_user_date", columnList = "user_id, date")
    ]
)
class LetterOpeningStat(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @Column(nullable = false)
    var freeOpensUsedToday: Int = 0,

    @Column(nullable = false)
    var adWatchedToday: Boolean = false,

    @Column(nullable = false)
    val date: LocalDateTime = LocalDateTime.now()
) 