package com.richjun.dearglobe.domain.letter

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface LetterRepository : JpaRepository<Letter, Long> {
    
    @Query("SELECT l FROM Letter l WHERE l.isPublic = true AND (:country IS NULL OR l.user.countryCode = :country) AND l.user.gender = :gender ORDER BY l.createdAt DESC")
    fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
        @Param("country") country: String?,
        @Param("gender") gender: String
    ): List<Letter>
    
    @Query("SELECT l FROM Letter l WHERE l.isPublic = true AND (:country IS NULL OR l.user.countryCode = :country) ORDER BY l.createdAt DESC")
    fun findLettersByCountryOrderByCreatedAtDesc(
        @Param("country") country: String?
    ): List<Letter>
    
    @Query("SELECT l FROM Letter l WHERE l.isPublic = true AND (:country IS NULL OR l.user.countryCode = :country) AND l.user.gender = :gender ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryAndUserGenderOrderByCountryAsc(
        @Param("country") country: String?,
        @Param("gender") gender: String
    ): List<Letter>
    
    @Query("SELECT l FROM Letter l WHERE l.isPublic = true AND (:country IS NULL OR l.user.countryCode = :country) ORDER BY l.user.countryCode ASC")
    fun findLettersByCountryOrderByCountryAsc(
        @Param("country") country: String?
    ): List<Letter>
    
    fun findByUserId(userId: Long): List<Letter>

    // 대화 관련 추가 메서드들
    fun findByConversationIdOrderByCreatedAtAsc(conversationId: Long): List<Letter>
    
    fun findFirstByConversationIdOrderByCreatedAtDesc(conversationId: Long): Letter?
    
    fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId: Long, conversationId: Long): Letter?
} 