package com.richjun.dearglobe.domain.support

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

@Repository
interface NoticeRepository : JpaRepository<Notice, Long> {
    fun findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc(): List<Notice>
    fun findByIsActiveTrueAndCategoryOrderByIsImportantDescCreatedAtDesc(category: NoticeCategory): List<Notice>
    fun findByCategory(category: NoticeCategory): List<Notice>
}

@Repository
interface FaqRepository : JpaRepository<Faq, Long> {
    fun findByIsActiveTrueOrderByCategoryAscDisplayOrderAsc(): List<Faq>
    fun findByIsActiveTrueAndCategoryOrderByDisplayOrderAsc(category: FaqCategory): List<Faq>
} 