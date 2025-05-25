package com.richjun.dearglobe.domain.inquiry

import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "inquiries",
    indexes = [
        Index(name = "idx_inquiry_user_deleted", columnList = "user_id, isDeleted"),
        Index(name = "idx_inquiry_status_deleted", columnList = "status, isDeleted")
    ]
)
class Inquiry(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: InquiryCategory,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: InquiryStatus = InquiryStatus.PENDING,

    @Column(columnDefinition = "TEXT")
    var answer: String? = null,

    @Column(nullable = false)
    var isDeleted: Boolean = false,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class InquiryCategory {
    GENERAL,    // 일반 문의
    TECHNICAL,  // 기술 문의
    BUG,        // 버그 신고
    FEATURE,    // 기능 제안
    OTHER       // 기타
}

enum class InquiryStatus {
    PENDING,    // 대기중
    IN_PROGRESS,// 처리중
    COMPLETED,  // 완료
    REJECTED    // 반려
} 