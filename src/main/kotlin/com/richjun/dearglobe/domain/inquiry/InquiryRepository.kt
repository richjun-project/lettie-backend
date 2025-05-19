package com.richjun.dearglobe.domain.inquiry

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InquiryRepository : JpaRepository<Inquiry, Long> {
    fun findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(userId: Long, pageable: Pageable): Page<Inquiry>
    fun findByIsDeletedFalseOrderByCreatedAtDesc(pageable: Pageable): Page<Inquiry>
    fun findByCategoryAndIsDeletedFalseOrderByCreatedAtDesc(category: InquiryCategory, pageable: Pageable): Page<Inquiry>
    fun findByStatusAndIsDeletedFalseOrderByCreatedAtDesc(status: InquiryStatus, pageable: Pageable): Page<Inquiry>
} 