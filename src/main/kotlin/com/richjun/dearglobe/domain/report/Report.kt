package com.richjun.dearglobe.domain.report

import com.richjun.dearglobe.domain.report.ReportReasonType
import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "reports",
    indexes = [
        Index(name = "idx_report_reported_user_id", columnList = "reported_user_id"),
        Index(name = "idx_report_status", columnList = "status")
    ]
)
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
    @Column(name = "reason_type")
    val reasonType: ReportReasonType,
    
    @Column(name = "detail_reason")
    val detailReason: String,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    var status: ReportStatus = ReportStatus.PENDING,
    
    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class ReportStatus {
    PENDING,    // 검토 대기중
    ACCEPTED,   // 수락됨 (처리됨)
    REJECTED,   // 거부됨 (무효한 신고)
    REVIEWING   // 검토중
} 