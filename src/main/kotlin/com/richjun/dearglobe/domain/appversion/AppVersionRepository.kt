package com.richjun.dearglobe.domain.appversion

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AppVersionRepository : JpaRepository<AppVersion, Long> {
    fun findByPlatformAndIsActiveTrueOrderByBuildNumberDesc(platform: Platform): List<AppVersion>
    fun findByPlatformAndBuildNumberGreaterThanAndIsActiveTrueOrderByBuildNumberDesc(
        platform: Platform,
        buildNumber: Int
    ): List<AppVersion>
} 