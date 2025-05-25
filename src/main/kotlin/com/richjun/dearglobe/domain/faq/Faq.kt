package com.richjun.dearglobe.domain.faq

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "support_faqs",
    indexes = [
        Index(name = "idx_faq_active_order", columnList = "isActive, displayOrder")
    ]
)
class Faq(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var question: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var answer: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: FaqCategory,

    @Column(nullable = false)
    var displayOrder: Int = 0,

    @Column(nullable = false)
    var isActive: Boolean = true,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) 