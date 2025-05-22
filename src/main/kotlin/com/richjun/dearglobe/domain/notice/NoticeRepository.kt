package com.richjun.dearglobe.domain.notice

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NoticeRepository : JpaRepository<Notice, Long> {
    fun findByIsActiveTrue(): List<Notice>
    
    fun findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc(pageable: Pageable): Page<Notice>
    
    fun findByCategoryAndIsActiveTrueOrderByIsImportantDescCreatedAtDesc(category: NoticeCategory, pageable: Pageable): Page<Notice>
    
    fun findByIsImportantTrueAndIsActiveTrueOrderByCreatedAtDesc(): List<Notice>
} 