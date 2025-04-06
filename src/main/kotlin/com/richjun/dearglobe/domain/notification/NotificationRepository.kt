package com.richjun.dearglobe.domain.notification

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface NotificationRepository : JpaRepository<Notification, Long> {
    
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Notification>
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = false")
    fun countUnreadByUserId(@Param("userId") userId: Long): Int
    
    fun findByUserIdAndIdIn(userId: Long, ids: List<Long>): List<Notification>
} 