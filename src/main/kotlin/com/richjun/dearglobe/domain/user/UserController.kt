package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.user.dto.*
import com.richjun.dearglobe.global.service.S3Service
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1")
class UserController(
    private val userService: UserService,
    private val s3Service: S3Service
) {
    @PostMapping("/profile/image")
    fun uploadProfileImage(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<Map<String, String>> {
        val imageUrl = s3Service.uploadImage(file)
        return ResponseEntity.ok(mapOf("imageUrl" to imageUrl))
    }

    @GetMapping("/profile")
    fun getProfile(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ProfileResponse> {
        return ResponseEntity.ok(userService.getProfile(userDetails.username))
    }

    @GetMapping("/profile/status")
    fun getProfileCreateStatus(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ProfileCreateStatusResponse> {
        return ResponseEntity.ok(userService.getProfileCreateStatus(userDetails.username))
    }


    @PostMapping("/profile")
    fun createProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ProfileCreateRequest
    ): ResponseEntity<ProfileCreateResponse> {
        return ResponseEntity.ok(userService.createProfile(userDetails.username, request))
    }

    @PutMapping("/profile")
    fun updateProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: ProfileUpdateRequest
    ): ResponseEntity<ProfileResponse> {
        return ResponseEntity.ok(userService.updateProfile(userDetails.username, request))
    }

    @GetMapping("/interests")
    fun getInterests(): ResponseEntity<InterestResponse> {
        return ResponseEntity.ok(userService.getAvailableInterests())
    }

    @GetMapping("/notification-settings")
    fun getNotificationSettings(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<NotificationSettingsResponse> {
        return ResponseEntity.ok(userService.getNotificationSettings(userDetails.username))
    }

    @PutMapping("/notification-settings")
    fun updateNotificationSettings(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: NotificationSettingsUpdateRequest
    ): ResponseEntity<NotificationSettingsResponse> {
        return ResponseEntity.ok(userService.updateNotificationSettings(userDetails.username, request))
    }

    @GetMapping("/language-settings")
    fun getLanguageSettings(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<LanguageSettingsResponse> {
        return ResponseEntity.ok(userService.getLanguageSettings(userDetails.username))
    }

    @PutMapping("/language-settings")
    fun updateLanguageSettings(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: LanguageSettingsUpdateRequest
    ): ResponseEntity<LanguageSettingsResponse> {
        return ResponseEntity.ok(userService.updateLanguageSettings(userDetails.username, request))
    }

    @PostMapping("/logout")
    fun logout(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Void> {
        userService.logout(userDetails.username)
        return ResponseEntity.ok().build()
    }
} 