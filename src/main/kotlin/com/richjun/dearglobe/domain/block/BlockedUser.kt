package com.richjun.dearglobe.domain.block

import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.block.BlockReasonType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "blocked_users",
    indexes = [
        Index(name = "idx_blocked_user_blocked", columnList = "user_id, blocked_user_id")
    ]
)
class BlockedUser(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blocked_user_id")
    val blockedUser: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "reason_type")
    val reasonType: BlockReasonType? = null,

    @Column(name = "reason")
    val reason: String? = null,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) 