package com.richjun.dearglobe.domain.appversion

import com.richjun.dearglobe.domain.appversion.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/app-versions")
class AppVersionController(
    private val appVersionService: AppVersionService
) {
    @GetMapping
    fun getAppVersions(
        @RequestParam platform: Platform
    ): ResponseEntity<AppVersionListResponse> {
        return ResponseEntity.ok(appVersionService.getAppVersions(platform))
    }

    @PostMapping
    fun createAppVersion(
        @Valid @RequestBody request: CreateAppVersionRequest
    ): ResponseEntity<AppVersionResponse> {
        val createdVersion = appVersionService.createAppVersion(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdVersion)
    }

    @PutMapping("/{id}")
    fun updateAppVersion(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateAppVersionRequest
    ): ResponseEntity<AppVersionResponse> {
        return ResponseEntity.ok(appVersionService.updateAppVersion(id, request))
    }

    @PostMapping("/check")
    fun checkVersion(
        @Valid @RequestBody request: CheckVersionRequest
    ): ResponseEntity<CheckVersionResponse> {
        return ResponseEntity.ok(appVersionService.checkVersion(request))
    }
} 