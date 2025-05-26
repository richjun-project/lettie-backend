package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.user.Gender
import java.util.*

interface LetterRepositoryCustom {
    fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(countryCode: String, gender: Gender): List<Letter>
    fun findLettersByCountryOrderByCreatedAtDesc(countryCode: String): List<Letter>
    fun findLettersByCountryAndUserGenderOrderByCreatedAtAsc(countryCode: String, gender: Gender): List<Letter>
    fun findLettersByCountryOrderByCreatedAtAsc(countryCode: String): List<Letter>
    
    // conversation이 null인 편지만 조회하는 메서드들 (답장 가능한 편지)
    fun findAvailableLettersByCountryAndUserGenderOrderByCreatedAtDesc(countryCode: String, gender: Gender): List<Letter>
    fun findAvailableLettersByCountryOrderByCreatedAtDesc(countryCode: String): List<Letter>
    fun findAvailableLettersByCountryAndUserGenderOrderByCreatedAtAsc(countryCode: String, gender: Gender): List<Letter>
    fun findAvailableLettersByCountryOrderByCreatedAtAsc(countryCode: String): List<Letter>
    
    fun findByUserId(userId: Long): List<Letter>
    fun findByConversationIdOrderByCreatedAtAsc(conversationId: Long): List<Letter>
    fun findFirstByConversationIdOrderByCreatedAtDesc(conversationId: Long): Letter?
    fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId: Long, conversationId: Long): Letter?
    fun countByConversationId(conversationId: Long): Int
} 