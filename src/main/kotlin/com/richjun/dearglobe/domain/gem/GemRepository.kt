package com.richjun.dearglobe.domain.gem

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface GemTransactionRepository : JpaRepository<GemTransaction, Long> {
    fun findByUserId(userId: Long): List<GemTransaction>
    
    @Query("SELECT SUM(gt.amount) FROM GemTransaction gt WHERE gt.user.id = :userId AND gt.type IN ('PURCHASE', 'REWARD')")
    fun getTotalIncoming(@Param("userId") userId: Long): Int?
    
    @Query("SELECT SUM(gt.amount) FROM GemTransaction gt WHERE gt.user.id = :userId AND gt.type = 'USAGE'")
    fun getTotalOutgoing(@Param("userId") userId: Long): Int?
    
    @Query("SELECT COUNT(gt) FROM GemTransaction gt WHERE gt.user.id = :userId AND gt.type = 'PURCHASE'")
    fun countPurchaseTransactions(@Param("userId") userId: Long): Long
}

@Repository
interface GemPackageRepository : JpaRepository<GemPackage, Long> {
    fun findByIsActiveTrue(): List<GemPackage>
    
    fun findByIsActiveTrueAndIsPopularTrue(): List<GemPackage>
}

@Repository
interface LetterOpeningStatRepository : JpaRepository<LetterOpeningStat, Long> {
    fun findByUserIdAndDate(userId: Long, date: LocalDateTime): LetterOpeningStat?
} 