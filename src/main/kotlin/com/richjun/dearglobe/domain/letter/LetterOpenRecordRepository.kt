package com.richjun.dearglobe.domain.letter

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LetterOpenRecordRepository : JpaRepository<LetterOpenRecord, Long> {
    fun existsByUserIdAndLetterId(userId: Long, letterId: Long): Boolean
    fun findByUserIdAndLetterId(userId: Long, letterId: Long): LetterOpenRecord?
} 