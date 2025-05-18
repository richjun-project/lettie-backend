package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.conversation.dto.BlockReasonType
import com.richjun.dearglobe.domain.conversation.dto.ReportReasonType
import com.richjun.dearglobe.domain.conversation.dto.ReportUserRequest
import com.richjun.dearglobe.domain.report.Report
import com.richjun.dearglobe.domain.report.ReportRepository
import com.richjun.dearglobe.domain.report.ReportResponse
import com.richjun.dearglobe.domain.report.ReportStatus
import com.richjun.dearglobe.global.exception.BadRequestException
import com.richjun.dearglobe.global.exception.ErrorCode
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class BlockedUserService(
    private val blockedUserRepository: BlockedUserRepository,
    private val userRepository: UserRepository,
    private val reportRepository: ReportRepository
) {

    @Transactional(readOnly = true)
    fun getBlockedUsers(email: String): List<BlockedUserResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val blockedUsers = blockedUserRepository.findByUserIdOrderByCreatedAtDesc(user.id)
        
        return blockedUsers.map { blockedUser ->
            BlockedUserResponse(
                id = blockedUser.id,
                userId = blockedUser.blockedUser.id,
                nickname = blockedUser.blockedUser.nickname,
                profileImageUrl = blockedUser.blockedUser.profileImageUrl,
                reasonType = blockedUser.reasonType,
                reason = blockedUser.reason,
                blockedAt = blockedUser.createdAt
            )
        }
    }
    
    @Transactional
    fun unblockUser(email: String, blockedUserId: Long) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        blockedUserRepository.deleteByUserIdAndBlockedUserId(user.id, blockedUserId)
    }
    
    @Transactional(readOnly = true)
    fun isUserBlocked(userId: Long, blockedUserId: Long): Boolean {
        return blockedUserRepository.findByUserIdAndBlockedUserId(userId, blockedUserId) != null
    }
    
    @Transactional
    fun reportUser(email: String, request: ReportUserRequest): ReportResponse {
        val reporter = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)
            
        val reportedUser = userRepository.findById(request.userId)
            .orElseThrow { NotFoundException("신고할 사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND) }
            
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
            reasonType = request.reasonType,
            detailReason = request.detailReason
        )
        
        val savedReport = reportRepository.save(report)
        
        // 콘솔에 로깅
        println("신고 접수: 사용자 ${reporter.id}가 사용자 ${reportedUser.id}를 신고했습니다")
        println("신고 사유 유형: ${request.reasonType}")
        println("신고 상세 사유: ${request.detailReason}")
        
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
    fun getBlockedUserIds(userId: Long): List<Long> {
        return blockedUserRepository.findByUserIdOrderByCreatedAtDesc(userId)
            .map { it.blockedUser.id }
    }
}

data class BlockedUserResponse(
    val id: Long,
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val reasonType: BlockReasonType?,
    val reason: String?,
    val blockedAt: java.time.LocalDateTime
) 