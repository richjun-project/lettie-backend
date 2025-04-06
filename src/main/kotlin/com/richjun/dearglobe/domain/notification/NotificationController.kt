package com.richjun.dearglobe.domain.notification

import com.richjun.dearglobe.domain.notification.dto.NotificationListResponse
import com.richjun.dearglobe.domain.notification.dto.NotificationMarkReadRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {

    @GetMapping
    fun getNotifications(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<NotificationListResponse> {
        return ResponseEntity.ok(notificationService.getNotifications(userDetails.username))
    }

    @PostMapping("/read")
    fun markNotificationsAsRead(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: NotificationMarkReadRequest
    ): ResponseEntity<Void> {
        notificationService.markNotificationsAsRead(userDetails.username, request)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/read-all")
    fun markAllNotificationsAsRead(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Void> {
        notificationService.markAllNotificationsAsRead(userDetails.username)
        return ResponseEntity.ok().build()
    }
} 