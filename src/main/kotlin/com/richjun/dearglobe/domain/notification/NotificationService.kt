package com.richjun.dearglobe.domain.notification

import com.richjun.dearglobe.domain.notification.dto.NotificationListResponse
import com.richjun.dearglobe.domain.notification.dto.NotificationMarkReadRequest
import com.richjun.dearglobe.domain.notification.dto.NotificationResponse
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {

    @Transactional(readOnly = true)
    fun getNotifications(email: String): NotificationListResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.id)
        val unreadCount = notificationRepository.countUnreadByUserId(user.id)
        
        return NotificationListResponse(
            notifications = notifications.map { notification ->
                NotificationResponse(
                    id = notification.id,
                    title = notification.title,
                    content = notification.content,
                    type = notification.type,
                    referenceId = notification.referenceId,
                    isRead = notification.isRead,
                    createdAt = notification.createdAt
                )
            },
            unreadCount = unreadCount
        )
    }
    
    @Transactional
    fun markNotificationsAsRead(email: String, request: NotificationMarkReadRequest) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notifications = notificationRepository.findByUserIdAndIdIn(user.id, request.notificationIds)
        
        notifications.forEach { notification ->
            notification.isRead = true
        }
        
        notificationRepository.saveAll(notifications)
    }
    
    @Transactional
    fun markAllNotificationsAsRead(email: String) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.id)
        
        notifications.forEach { notification ->
            notification.isRead = true
        }
        
        notificationRepository.saveAll(notifications)
    }
    
    @Transactional
    fun createNotification(userId: Long, title: String, content: String, type: NotificationType, referenceId: Long? = null) {
        val user = userRepository.findById(userId)
            .orElseThrow { NotFoundException("사용자를 찾을 수 없습니다") }
            
        val notification = Notification(
            user = user,
            title = title,
            content = content,
            type = type,
            referenceId = referenceId
        )
        
        notificationRepository.save(notification)
    }
} 