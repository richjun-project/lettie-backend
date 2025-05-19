package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.user.dto.*
import com.richjun.dearglobe.global.service.S3Service
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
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
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<ProfileResponse> {
        return ResponseEntity.ok(userService.getProfile(userDetails.getEmail()))
    }

    @GetMapping("/profile/status")
    fun getProfileCreateStatus(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<ProfileCreateStatusResponse> {
        return ResponseEntity.ok(userService.getProfileCreateStatus(userDetails.getEmail()))
    }

    @PostMapping("/profile")
    fun createProfile(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: ProfileCreateRequest
    ): ResponseEntity<ProfileCreateResponse> {
        return ResponseEntity.ok(userService.createProfile(userDetails.getEmail(), request))
    }

    @PutMapping("/profile")
    fun updateProfile(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: ProfileUpdateRequest
    ): ResponseEntity<ProfileResponse> {
        return ResponseEntity.ok(userService.updateProfile(userDetails.getEmail(), request))
    }

    @GetMapping("/interests")
    fun getInterests(): ResponseEntity<InterestResponse> {
        return ResponseEntity.ok(userService.getAvailableInterests())
    }

    @GetMapping("/notification-settings")
    fun getNotificationSettings(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<NotificationSettingsResponse> {
        return ResponseEntity.ok(userService.getNotificationSettings(userDetails.getEmail()))
    }

    @PutMapping("/notification-settings")
    fun updateNotificationSettings(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: NotificationSettingsUpdateRequest
    ): ResponseEntity<NotificationSettingsResponse> {
        return ResponseEntity.ok(userService.updateNotificationSettings(userDetails.getEmail(), request))
    }

    @GetMapping("/language-settings")
    fun getLanguageSettings(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<LanguageSettingsResponse> {
        return ResponseEntity.ok(userService.getLanguageSettings(userDetails.getEmail()))
    }

    @PutMapping("/language-settings")
    fun updateLanguageSettings(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: LanguageSettingsUpdateRequest
    ): ResponseEntity<LanguageSettingsResponse> {
        return ResponseEntity.ok(userService.updateLanguageSettings(userDetails.getEmail(), request))
    }

    @PostMapping("/logout")
    fun logout(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<Void> {
        userService.logout(userDetails.getEmail())
        return ResponseEntity.ok().build()
    }

    // FCM 토큰 업데이트 API
    @PostMapping("/fcm-token")
    fun updateFcmToken(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: FcmTokenRequest
    ): ResponseEntity<FcmTokenResponse> {
        userService.updateFcmToken(userDetails.getEmail(), request.fcmToken)
        return ResponseEntity.ok(
            FcmTokenResponse(
                success = true,
                message = "FCM 토큰이 성공적으로 업데이트되었습니다."
            )
        )
    }

    @DeleteMapping("/account")
    fun deleteAccount(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: DeleteAccountRequest
    ): ResponseEntity<DeleteAccountResponse> {
        return ResponseEntity.ok(userService.deleteAccount(userDetails.getEmail(), request))
    }
} 