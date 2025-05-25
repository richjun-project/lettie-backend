package com.richjun.dearglobe.domain.appversion

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "app_versions",
    indexes = [
        Index(name = "idx_app_version_platform_active", columnList = "platform, isActive")
    ]
)
class AppVersion(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var version: String,

    @Column(nullable = false)
    var buildNumber: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var platform: Platform,

    @Column(columnDefinition = "TEXT", nullable = false)
    var releaseNotes: String,

    @Column(nullable = false)
    var isForceUpdate: Boolean = false,

    @Column(nullable = false)
    var isActive: Boolean = true,

    @Column(nullable = false)
    var downloadUrl: String,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class Platform {
    ANDROID,
    IOS
} 