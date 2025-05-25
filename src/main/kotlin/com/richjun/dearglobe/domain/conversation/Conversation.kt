package com.richjun.dearglobe.domain.conversation

import com.querydsl.core.annotations.QueryEntity
import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "conversations",
    indexes = [
        Index(name = "idx_conversation_user_id", columnList = "user_id"),
        Index(name = "idx_conversation_partner_id", columnList = "partner_id"),
        Index(name = "idx_conversation_user_partner", columnList = "user_id, partner_id"),
        Index(name = "idx_conversation_updated_at", columnList = "updatedAt")
    ]
)
@QueryEntity
class Conversation(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id")
    val partner: User,

    @Column(nullable = false)
    var exchangeCount: Int = 0,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var contactExchangeStatus: ContactExchangeStatus = ContactExchangeStatus.NOT_ELIGIBLE,

    @Column
    var userContactShared: Boolean = false,

    @Column
    var partnerContactShared: Boolean = false,

    @Column
    var requesterId: Long? = null,

    @Column
    var isBlocked: Boolean = false,

    @Column
    var blockedBy: Long? = null,

    @Column(nullable = false)
    var isDeleted: Boolean = false,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class ContactExchangeStatus {
    NOT_ELIGIBLE,  // 아직 5번의 교환이 이루어지지 않음
    ELIGIBLE,      // 교환 가능하지만 아직 요청하지 않음
    REQUESTED,     // 요청됨
    APPROVED,       // 서로 승인됨
    REJECTED,       // 서로 거절됨
}