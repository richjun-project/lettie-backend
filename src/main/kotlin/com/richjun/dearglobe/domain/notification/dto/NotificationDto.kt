package com.richjun.dearglobe.domain.notification.dto

import com.richjun.dearglobe.domain.notification.NotificationType
import java.time.LocalDateTime

data class NotificationResponse(
    val id: Long,
    val title: String,
    val content: String,
    val type: NotificationType,
    val referenceId: Long?,
    val isRead: Boolean,
    val createdAt: LocalDateTime
)

data class NotificationListResponse(
    val notifications: List<NotificationResponse>,
    val unreadCount: Int
)

data class NotificationMarkReadRequest(
    val notificationIds: List<Long>
)

data class NotificationDeleteRequest(
    val notificationIds: List<Long>
)

data class NotificationDeleteResponse(
    val success: Boolean,
    val message: String
) 