package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.user.dto.ProfileResponse
import com.richjun.dearglobe.domain.user.dto.UpdateProfileRequest
import com.richjun.dearglobe.domain.user.dto.UpdateProfileResponse
import com.richjun.dearglobe.global.service.S3Service
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/users")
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

    @PutMapping("/profile")
    fun updateProfile(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: UpdateProfileRequest
    ): ResponseEntity<UpdateProfileResponse> {
        return ResponseEntity.ok(userService.updateProfile(userDetails.username, request))
    }

    @GetMapping("/profile")
    fun getProfile(
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<ProfileResponse> {
        return ResponseEntity.ok(userService.getProfile(userDetails.username))
    }
} 