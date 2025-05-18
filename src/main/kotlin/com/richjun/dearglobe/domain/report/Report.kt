package com.richjun.dearglobe.domain.report

import com.richjun.dearglobe.domain.conversation.dto.ReportReasonType
import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(name = "reports")
class Report(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    val reporter: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user_id")
    val reportedUser: User,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val reasonType: ReportReasonType,
    
    @Column(nullable = false)
    val detailReason: String,
    
    @Column(nullable = false)
    var status: ReportStatus = ReportStatus.PENDING,
    
    @Column
    var reviewNote: String? = null,
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class ReportStatus {
    PENDING,    // 검토 대기중
    ACCEPTED,   // 수락됨 (처리됨)
    REJECTED,   // 거부됨 (무효한 신고)
    REVIEWING   // 검토중
} 