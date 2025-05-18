package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.conversation.dto.BlockReasonType
import com.richjun.dearglobe.domain.conversation.dto.ReportUserRequest
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BlockedUserService(
    private val blockedUserRepository: BlockedUserRepository,
    private val userRepository: UserRepository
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
    fun reportUser(email: String, request: ReportUserRequest) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val reportedUser = userRepository.findById(request.userId)
            .orElseThrow { NotFoundException("신고할 사용자를 찾을 수 없습니다") }
            
        // 여기에 실제 신고 처리 로직 추가
        // 예: 신고 내역 저장, 관리자에게 알림 등
        println("신고 접수: 사용자 ${user.id}가 사용자 ${reportedUser.id}를 신고했습니다")
        println("신고 사유: ${request.reason}")
        
        // 향후 신고 테이블 추가 시 확장 가능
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