package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.user.Gender
import java.util.*

interface LetterRepositoryCustom {
    fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(countryCode: String, gender: Gender): List<Letter>
    fun findLettersByCountryOrderByCreatedAtDesc(countryCode: String): List<Letter>
    fun findLettersByCountryAndUserGenderOrderByCreatedAtAsc(countryCode: String, gender: Gender): List<Letter>
    fun findLettersByCountryOrderByCreatedAtAsc(countryCode: String): List<Letter>
    fun findByUserId(userId: Long): List<Letter>
    fun findByConversationIdOrderByCreatedAtAsc(conversationId: Long): List<Letter>
    fun findFirstByConversationIdOrderByCreatedAtDesc(conversationId: Long): Letter?
    fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId: Long, conversationId: Long): Letter?
    fun countByConversationId(conversationId: Long): Int
} 