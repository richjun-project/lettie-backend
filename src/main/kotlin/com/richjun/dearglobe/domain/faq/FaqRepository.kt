package com.richjun.dearglobe.domain.faq

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository


@Repository
interface FaqRepository : JpaRepository<Faq, Long> {
    fun findByIsActiveTrueOrderByCategoryAscDisplayOrderAsc(): List<Faq>
    fun findByIsActiveTrueAndCategoryOrderByDisplayOrderAsc(category: FaqCategory): List<Faq>
} 