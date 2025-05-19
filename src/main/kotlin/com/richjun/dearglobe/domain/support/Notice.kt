package com.richjun.dearglobe.domain.support

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import com.richjun.dearglobe.domain.support.dto.NoticeResponse

@Entity
@Table(name = "support_notices")
class Notice(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: NoticeCategory,

    @Column(nullable = false)
    var isImportant: Boolean = false,

    @Column(nullable = false)
    var isActive: Boolean = true,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

fun Notice.toResponse(): NoticeResponse = NoticeResponse(
    id = this.id,
    title = this.title,
    content = this.content,
    category = this.category,
    isImportant = this.isImportant,
    createdAt = this.createdAt,
    updatedAt = this.updatedAt
) 