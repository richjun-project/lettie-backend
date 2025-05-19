package com.richjun.dearglobe.domain.notice

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NoticeRepository : JpaRepository<Notice, Long> {
    fun findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc(): List<Notice>
    fun findByIsActiveTrueAndCategoryOrderByIsImportantDescCreatedAtDesc(category: NoticeCategory): List<Notice>
} 