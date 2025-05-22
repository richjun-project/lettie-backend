package com.richjun.dearglobe.domain.block

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BlockedUserRepository : JpaRepository<BlockedUser, Long> {
    
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<BlockedUser>
    
    fun findByUserIdAndBlockedUserId(userId: Long, blockedUserId: Long): BlockedUser?
    
    fun deleteByUserIdAndBlockedUserId(userId: Long, blockedUserId: Long)
} 