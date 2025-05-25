package com.richjun.dearglobe.domain.notification

import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "notifications",
    indexes = [
        Index(name = "idx_notification_user_read", columnList = "user_id, isRead"),
        Index(name = "idx_notification_user_created", columnList = "user_id, createdAt")
    ]
)
class Notification(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @Column(nullable = false)
    var title: String,

    @Column(nullable = false)
    var content: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val type: NotificationType,

    @Column
    var referenceId: Long? = null,

    @Column(nullable = false)
    var isRead: Boolean = false,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class NotificationType {
    NEW_LETTER,               // 새 편지
    CONTACT_EXCHANGE_REQUEST, // 연락처 교환 요청
    CONTACT_EXCHANGE_APPROVED, // 연락처 교환 승인
    CONTACT_EXCHANGE_REJECTED, // 연락처 교환 거절
    EXCHANGE_ELIGIBLE,             // 연락처 교환 가능
    CONVERSATION_DELETED, // 대화 삭제
    LETTER_OPENED,         // 편지 열림
    SYSTEM_NOTICE            // 시스템 공지
} 