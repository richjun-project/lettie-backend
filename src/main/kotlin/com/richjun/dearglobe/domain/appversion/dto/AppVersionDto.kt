package com.richjun.dearglobe.domain.appversion.dto

import com.richjun.dearglobe.domain.appversion.Platform
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class AppVersionResponse(
    val id: Long,
    val version: String,
    val buildNumber: Int,
    val platform: Platform,
    val releaseNotes: String,
    val isForceUpdate: Boolean,
    val downloadUrl: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

data class AppVersionListResponse(
    val versions: List<AppVersionResponse>
)

data class CreateAppVersionRequest(
    @field:NotBlank(message = "버전은 필수입니다")
    val version: String,

    @field:NotNull(message = "빌드 번호는 필수입니다")
    @field:Min(value = 1, message = "빌드 번호는 1 이상이어야 합니다")
    val buildNumber: Int,

    @field:NotNull(message = "플랫폼은 필수입니다")
    val platform: Platform,

    @field:NotBlank(message = "릴리즈 노트는 필수입니다")
    val releaseNotes: String,

    val isForceUpdate: Boolean = false,

    @field:NotBlank(message = "다운로드 URL은 필수입니다")
    val downloadUrl: String
)

data class UpdateAppVersionRequest(
    @field:NotBlank(message = "버전은 필수입니다")
    val version: String,

    @field:NotNull(message = "빌드 번호는 필수입니다")
    @field:Min(value = 1, message = "빌드 번호는 1 이상이어야 합니다")
    val buildNumber: Int,

    @field:NotBlank(message = "릴리즈 노트는 필수입니다")
    val releaseNotes: String,

    val isForceUpdate: Boolean = false,

    @field:NotBlank(message = "다운로드 URL은 필수입니다")
    val downloadUrl: String,

    val isActive: Boolean = true
)

data class CheckVersionRequest(
    @field:NotNull(message = "현재 버전은 필수입니다")
    val currentVersion: String,

    @field:NotNull(message = "현재 빌드 번호는 필수입니다")
    @field:Min(value = 1, message = "빌드 번호는 1 이상이어야 합니다")
    val currentBuildNumber: Int,

    @field:NotNull(message = "플랫폼은 필수입니다")
    val platform: Platform
)

data class CheckVersionResponse(
    val hasUpdate: Boolean,
    val isForceUpdate: Boolean,
    val latestVersion: String,
    val latestBuildNumber: Int,
    val releaseNotes: String,
    val downloadUrl: String
) 