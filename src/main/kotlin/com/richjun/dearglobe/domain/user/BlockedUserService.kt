package com.richjun.dearglobe.domain.user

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
}

data class BlockedUserResponse(
    val id: Long,
    val userId: Long,
    val nickname: String,
    val profileImageUrl: String?,
    val reason: String?,
    val blockedAt: java.time.LocalDateTime
) 