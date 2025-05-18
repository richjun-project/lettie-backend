package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.conversation.dto.BlockReasonType
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime

@Entity
@Table(name = "blocked_users")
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
    var reasonType: BlockReasonType? = null,

    @Column
    var reason: String? = null,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
) 