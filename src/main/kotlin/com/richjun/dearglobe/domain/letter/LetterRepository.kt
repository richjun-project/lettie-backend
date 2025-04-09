package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.user.Gender
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface LetterRepository : JpaRepository<Letter, Long> {

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') AND l.user.gender = :gender ORDER BY l.createdAt DESC")
    fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
        @Param("countryCode") countryCode: String,
        @Param("gender") gender: Gender
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') ORDER BY l.createdAt DESC")
    fun findLettersByCountryOrderByCreatedAtDesc(
        @Param("countryCode") countryCode: String
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') AND l.user.gender = :gender ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryAndUserGenderOrderByCountryAsc(
        @Param("countryCode") countryCode: String,
        @Param("gender") gender: Gender
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryOrderByCountryAsc(
        @Param("countryCode") countryCode: String
    ): List<Letter>
    
    fun findByUserId(userId: Long): List<Letter>

    // 대화 관련 추가 메서드들
    fun findByConversationIdOrderByCreatedAtAsc(conversationId: Long): List<Letter>
    
    fun findFirstByConversationIdOrderByCreatedAtDesc(conversationId: Long): Letter?
    
    fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId: Long, conversationId: Long): Letter?
} 