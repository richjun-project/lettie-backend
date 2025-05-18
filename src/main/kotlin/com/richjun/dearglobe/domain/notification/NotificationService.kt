package com.richjun.dearglobe.domain.notification

import com.richjun.dearglobe.domain.notification.dto.NotificationListResponse
import com.richjun.dearglobe.domain.notification.dto.NotificationMarkReadRequest
import com.richjun.dearglobe.domain.notification.dto.NotificationResponse
import com.richjun.dearglobe.domain.notification.dto.NotificationDeleteRequest
import com.richjun.dearglobe.domain.notification.dto.NotificationDeleteResponse
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.NotFoundException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {
    private val logger = LoggerFactory.getLogger(NotificationService::class.java)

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

    @Transactional
    fun deleteNotifications(email: String, request: NotificationDeleteRequest): NotificationDeleteResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notifications = notificationRepository.findByUserIdAndIdIn(user.id, request.notificationIds)
        
        if (notifications.isEmpty()) {
            return NotificationDeleteResponse(
                success = false,
                message = "삭제할 알림이 없습니다"
            )
        }
        
        notificationRepository.deleteAll(notifications)
        logger.info("사용자(ID: ${user.id})의 알림 ${notifications.size}개 삭제 완료")
        
        return NotificationDeleteResponse(
            success = true,
            message = "${notifications.size}개의 알림이 삭제되었습니다"
        )
    }
    
    @Transactional
    fun deleteAllNotifications(email: String): NotificationDeleteResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.id)
        val count = notifications.size
        
        if (notifications.isEmpty()) {
            return NotificationDeleteResponse(
                success = false,
                message = "삭제할 알림이 없습니다"
            )
        }
        
        notificationRepository.deleteAll(notifications)
        logger.info("사용자(ID: ${user.id})의 모든 알림(${count}개) 삭제 완료")
        
        return NotificationDeleteResponse(
            success = true,
            message = "모든 알림(${count}개)이 삭제되었습니다"
        )
    }
    
    @Transactional
    fun deleteNotification(email: String, notificationId: Long): NotificationDeleteResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val notification = notificationRepository.findById(notificationId).orElse(null)
        
        if (notification == null || notification.user.id != user.id) {
            return NotificationDeleteResponse(
                success = false,
                message = "삭제할 알림이 없거나 권한이 없습니다"
            )
        }
        
        notificationRepository.delete(notification)
        logger.info("사용자(ID: ${user.id})의 알림(ID: ${notificationId}) 삭제 완료")
        
        return NotificationDeleteResponse(
            success = true,
            message = "알림이 삭제되었습니다"
        )
    }
} 