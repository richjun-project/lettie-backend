package com.richjun.dearglobe.domain.support

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(name = "notices")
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

enum class NoticeCategory {
    ANNOUNCEMENT,    // 공지사항
    UPDATE,          // 업데이트
    EVENT,           // 이벤트
    MAINTENANCE      // 점검
}

@Entity
@Table(name = "faqs")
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

enum class FaqCategory {
    ACCOUNT,          // 계정
    LETTER,           // 편지
    CONTACT_EXCHANGE, // 연락처 교환
    PAYMENT,          // 결제
    GEM,              // 젬
    ETC               // 기타
} 