package com.richjun.dearglobe.domain.appversion

import com.richjun.dearglobe.domain.appversion.dto.*
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AppVersionService(
    private val appVersionRepository: AppVersionRepository
) {
    @Transactional(readOnly = true)
    fun getAppVersions(platform: Platform): AppVersionListResponse {
        val versions = appVersionRepository.findByPlatformAndIsActiveTrueOrderByBuildNumberDesc(platform)
        return AppVersionListResponse(
            versions = versions.map { it.toResponse() }
        )
    }

    @Transactional
    fun createAppVersion(request: CreateAppVersionRequest): AppVersionResponse {
        val appVersion = AppVersion(
            version = request.version,
            buildNumber = request.buildNumber,
            platform = request.platform,
            releaseNotes = request.releaseNotes,
            isForceUpdate = request.isForceUpdate,
            downloadUrl = request.downloadUrl
        )

        val savedVersion = appVersionRepository.save(appVersion)
        return savedVersion.toResponse()
    }

    @Transactional
    fun updateAppVersion(id: Long, request: UpdateAppVersionRequest): AppVersionResponse {
        val appVersion = appVersionRepository.findById(id)
            .orElseThrow { NotFoundException("앱 버전을 찾을 수 없습니다: ID $id") }

        appVersion.version = request.version
        appVersion.buildNumber = request.buildNumber
        appVersion.releaseNotes = request.releaseNotes
        appVersion.isForceUpdate = request.isForceUpdate
        appVersion.downloadUrl = request.downloadUrl
        appVersion.isActive = request.isActive

        val updatedVersion = appVersionRepository.save(appVersion)
        return updatedVersion.toResponse()
    }

    @Transactional(readOnly = true)
    fun checkVersion(request: CheckVersionRequest): CheckVersionResponse {
        val newerVersions = appVersionRepository
            .findByPlatformAndBuildNumberGreaterThanAndIsActiveTrueOrderByBuildNumberDesc(
                platform = request.platform,
                buildNumber = request.currentBuildNumber
            )

        if (newerVersions.isEmpty()) {
            return CheckVersionResponse(
                hasUpdate = false,
                isForceUpdate = false,
                latestVersion = request.currentVersion,
                latestBuildNumber = request.currentBuildNumber,
                releaseNotes = "",
                downloadUrl = ""
            )
        }

        val latestVersion = newerVersions.first()
        return CheckVersionResponse(
            hasUpdate = true,
            isForceUpdate = latestVersion.isForceUpdate,
            latestVersion = latestVersion.version,
            latestBuildNumber = latestVersion.buildNumber,
            releaseNotes = latestVersion.releaseNotes,
            downloadUrl = latestVersion.downloadUrl
        )
    }

    private fun AppVersion.toResponse() = AppVersionResponse(
        id = id,
        version = version,
        buildNumber = buildNumber,
        platform = platform,
        releaseNotes = releaseNotes,
        isForceUpdate = isForceUpdate,
        downloadUrl = downloadUrl,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
} 