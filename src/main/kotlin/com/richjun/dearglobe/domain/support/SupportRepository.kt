package com.richjun.dearglobe.domain.support

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NoticeRepository : JpaRepository<Notice, Long> {
    fun findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc(): List<Notice>
    fun findByIsActiveTrueAndCategoryOrderByIsImportantDescCreatedAtDesc(category: NoticeCategory): List<Notice>
}

@Repository
interface FaqRepository : JpaRepository<Faq, Long> {
    fun findByIsActiveTrueOrderByCategoryAscOrderAsc(): List<Faq>
    fun findByIsActiveTrueAndCategoryOrderByOrderAsc(category: FaqCategory): List<Faq>
} 