package com.richjun.dearglobe.domain.notification

import com.richjun.dearglobe.domain.notification.dto.NotificationListResponse
import com.richjun.dearglobe.domain.notification.dto.NotificationMarkReadRequest
import com.richjun.dearglobe.domain.notification.dto.NotificationDeleteRequest
import com.richjun.dearglobe.domain.notification.dto.NotificationDeleteResponse
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {

    @GetMapping
    fun getNotifications(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<NotificationListResponse> {
        return ResponseEntity.ok(notificationService.getNotifications(userDetails.getEmail()))
    }

    @PostMapping("/read")
    fun markNotificationsAsRead(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: NotificationMarkReadRequest
    ): ResponseEntity<Void> {
        notificationService.markNotificationsAsRead(userDetails.getEmail(), request)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/read-all")
    fun markAllNotificationsAsRead(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<Void> {
        notificationService.markAllNotificationsAsRead(userDetails.getEmail())
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{notificationId}")
    fun deleteNotification(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable notificationId: Long
    ): ResponseEntity<NotificationDeleteResponse> {
        val response = notificationService.deleteNotification(userDetails.getEmail(), notificationId)
        return ResponseEntity.ok(response)
    }
    
    @DeleteMapping
    fun deleteNotifications(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: NotificationDeleteRequest
    ): ResponseEntity<NotificationDeleteResponse> {
        val response = notificationService.deleteNotifications(userDetails.getEmail(), request)
        return ResponseEntity.ok(response)
    }
    
    @DeleteMapping("/all")
    fun deleteAllNotifications(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<NotificationDeleteResponse> {
        val response = notificationService.deleteAllNotifications(userDetails.getEmail())
        return ResponseEntity.ok(response)
    }
} 