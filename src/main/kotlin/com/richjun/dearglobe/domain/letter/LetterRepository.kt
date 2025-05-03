package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.user.Gender
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface LetterRepository : JpaRepository<Letter, Long> {

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND l.isReply = false AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') AND l.user.gender = :gender ORDER BY l.createdAt DESC")
    fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
        @Param("countryCode") countryCode: String,
        @Param("gender") gender: Gender
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND l.isReply = false AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') ORDER BY l.createdAt DESC")
    fun findLettersByCountryOrderByCreatedAtDesc(
        @Param("countryCode") countryCode: String
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND l.isReply = false AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') AND l.user.gender = :gender ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryAndUserGenderOrderByCountryAsc(
        @Param("countryCode") countryCode: String,
        @Param("gender") gender: Gender
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.isPublic = true AND l.isReply = false AND (l.user.countryCode = :countryCode OR :countryCode = 'ALL') ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryOrderByCountryAsc(
        @Param("countryCode") countryCode: String
    ): List<Letter>

    @Query("SELECT DISTINCT l FROM Letter l JOIN FETCH l.user LEFT JOIN FETCH l.tags WHERE l.user.id = :userId ORDER BY l.createdAt DESC")
    fun findByUserId(@Param("userId") userId: Long): List<Letter>

    // 대화 관련 추가 메서드들
    @Query("SELECT l FROM Letter l JOIN FETCH l.user WHERE l.conversation.id = :conversationId ORDER BY l.createdAt ASC")
    fun findByConversationIdOrderByCreatedAtAsc(@Param("conversationId") conversationId: Long): List<Letter>

    @Query("SELECT l FROM Letter l JOIN FETCH l.user WHERE l.conversation.id = :conversationId ORDER BY l.createdAt DESC LIMIT 1")
    fun findFirstByConversationIdOrderByCreatedAtDesc(@Param("conversationId") conversationId: Long): Letter?

    @Query("SELECT l FROM Letter l WHERE l.user.id = :userId AND l.conversation.id = :conversationId ORDER BY l.createdAt DESC")
    fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(
        @Param("userId") userId: Long,
        @Param("conversationId") conversationId: Long
    ): Letter?
} 