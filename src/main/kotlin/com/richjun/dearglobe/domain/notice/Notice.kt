package com.richjun.dearglobe.domain.notice

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "notices",
    indexes = [
        Index(name = "idx_notice_active_important_created", columnList = "isActive, isImportant, createdAt")
    ]
)
class Notice(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    var title: String,
    
    @Column(columnDefinition = "TEXT")
    var content: String,
    
    @Enumerated(EnumType.STRING)
    var category: NoticeCategory = NoticeCategory.ANNOUNCEMENT,
    
    var isImportant: Boolean = false,
    
    var isActive: Boolean = true,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)