package com.richjun.dearglobe.domain.report

import com.richjun.dearglobe.domain.conversation.dto.ReportReasonType
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.BadRequestException
import com.richjun.dearglobe.global.exception.ErrorCode
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ReportService(
    private val reportRepository: ReportRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun createReport(
        reporterEmail: String,
        reportedUserId: Long,
        reasonType: ReportReasonType,
        detailReason: String
    ): ReportResponse {
        val reporter = userRepository.findByEmail(reporterEmail)
            ?: throw NotFoundException("신고자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)
            
        val reportedUser = userRepository.findById(reportedUserId)
            .orElseThrow { NotFoundException("신고 대상자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND) }
            
        // 자기 자신을 신고하는 경우 방지
        if (reporter.id == reportedUser.id) {
            throw BadRequestException("자기 자신을 신고할 수 없습니다", ErrorCode.INVALID_REQUEST)
        }
        
        // 24시간 내에 동일한 사용자를 신고한 이력이 있는지 확인
        val oneDayAgo = LocalDateTime.now().minusDays(1)
        val recentReports = reportRepository.findByReporterIdAndReportedUserId(reporter.id, reportedUser.id)
            .filter { it.createdAt.isAfter(oneDayAgo) }
            
        if (recentReports.isNotEmpty()) {
            throw BadRequestException("24시간 내에 동일한 사용자에 대한 신고는 한 번만 가능합니다", ErrorCode.DUPLICATE_REPORT)
        }
        
        // 신고 기록 저장
        val report = Report(
            reporter = reporter,
            reportedUser = reportedUser,
            reasonType = reasonType,
            detailReason = detailReason
        )
        
        val savedReport = reportRepository.save(report)
        
        return ReportResponse(
            id = savedReport.id,
            reporterId = reporter.id,
            reportedUserId = reportedUser.id,
            reasonType = savedReport.reasonType,
            detailReason = savedReport.detailReason,
            status = savedReport.status,
            createdAt = savedReport.createdAt
        )
    }
    
    @Transactional(readOnly = true)
    fun getReportsByUser(email: String): List<ReportResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)
            
        val reports = reportRepository.findByReporterIdOrderByCreatedAtDesc(user.id)
        
        return reports.map { report ->
            ReportResponse(
                id = report.id,
                reporterId = report.reporter.id,
                reportedUserId = report.reportedUser.id,
                reasonType = report.reasonType,
                detailReason = report.detailReason,
                status = report.status,
                createdAt = report.createdAt
            )
        }
    }
    
    @Transactional
    fun updateReportStatus(reportId: Long, status: ReportStatus, reviewNote: String?): ReportResponse {
        val report = reportRepository.findById(reportId)
            .orElseThrow { NotFoundException("신고 내역을 찾을 수 없습니다", ErrorCode.REPORT_NOT_FOUND) }
        
        report.status = status
        report.reviewNote = reviewNote
        
        val updatedReport = reportRepository.save(report)
        
        return ReportResponse(
            id = updatedReport.id,
            reporterId = updatedReport.reporter.id,
            reportedUserId = updatedReport.reportedUser.id,
            reasonType = updatedReport.reasonType,
            detailReason = updatedReport.detailReason,
            status = updatedReport.status,
            createdAt = updatedReport.createdAt,
            reviewNote = updatedReport.reviewNote
        )
    }
    
    @Transactional(readOnly = true)
    fun getReportedUserIds(userId: Long): List<Long> {
        return reportRepository.findByReporterIdOrderByCreatedAtDesc(userId)
            .map { it.reportedUser.id }
    }
}

data class ReportResponse(
    val id: Long,
    val reporterId: Long,
    val reportedUserId: Long,
    val reasonType: ReportReasonType,
    val detailReason: String,
    val status: ReportStatus,
    val createdAt: LocalDateTime,
    val reviewNote: String? = null
) 