package com.richjun.dearglobe.domain.report

import com.richjun.dearglobe.domain.conversation.dto.ReportReasonType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ReportRepository : JpaRepository<Report, Long> {
    // 특정 사용자가 신고한 모든 내역 조회
    fun findByReporterIdOrderByCreatedAtDesc(reporterId: Long): List<Report>
    
    // 특정 사용자가 신고 당한 모든 내역 조회
    fun findByReportedUserIdOrderByCreatedAtDesc(reportedUserId: Long): List<Report>
    
    // 특정 사용자가 특정 사용자를 신고한 내역 조회
    fun findByReporterIdAndReportedUserId(reporterId: Long, reportedUserId: Long): List<Report>
    
    // 특정 상태의 신고 내역 조회
    fun findByStatus(status: ReportStatus): List<Report>
    
    // 특정 기간 내 접수된 신고 내역 조회
    fun findByCreatedAtBetween(startDate: LocalDateTime, endDate: LocalDateTime): List<Report>
    
    // 특정 이유 유형별 신고 내역 조회
    fun findByReasonType(reasonType: ReportReasonType): List<Report>
} 