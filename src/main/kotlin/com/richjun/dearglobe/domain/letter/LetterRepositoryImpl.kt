package com.richjun.dearglobe.domain.letter

import com.querydsl.core.types.dsl.BooleanExpression
import com.querydsl.jpa.impl.JPAQueryFactory
import com.richjun.dearglobe.domain.conversation.QConversation
import com.richjun.dearglobe.domain.user.Gender
import com.richjun.dearglobe.domain.user.QUser
import org.springframework.stereotype.Repository
import org.slf4j.LoggerFactory

@Repository
class LetterRepositoryImpl(
    private val queryFactory: JPAQueryFactory
) : LetterRepositoryCustom {

    private val logger = LoggerFactory.getLogger(this::class.java)
    private val letter = QLetter.letter
    private val user = QUser.user
    private val conversation = QConversation.conversation

    override fun findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
        countryCode: String,
        gender: Gender
    ): List<Letter> {
        logger.info("Finding letters by country: $countryCode and gender: $gender")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.user.gender.eq(gender),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.desc())
            .fetch()
            .also { logger.info("Found ${it.size} letters") }
    }

    override fun findLettersByCountryOrderByCreatedAtDesc(countryCode: String): List<Letter> {
        logger.info("Finding letters by country: $countryCode")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.desc())
            .fetch()
            .also { logger.info("Found ${it.size} letters") }
    }
    
    private fun countryCodeCondition(countryCode: String): BooleanExpression? {
        logger.info("countryCodeCondition - 입력된 countryCode: '$countryCode'")
        return if (countryCode == "ALL") {
            logger.info("모든 국가 조회 (조건 없음)")
            null // 모든 국가 포함, 조건 없음
        } else {
            logger.info("특정 국가 조회: '$countryCode'")
            letter.user.countryCode.eq(countryCode)
        }
    }

    override fun findByUserId(userId: Long): List<Letter> {
        logger.info("Finding letters by userId: $userId")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.user.id.eq(userId),
                letter.isDeleted.eq(false)
            )
            .orderBy(letter.createdAt.desc())
            .fetch()
            .also { logger.info("Found ${it.size} letters for user $userId") }
    }

    override fun findByConversationIdOrderByCreatedAtAsc(conversationId: Long): List<Letter> {
        return queryFactory
            .selectFrom(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .innerJoin(letter.conversation)
            .where(
                letter.conversation.id.eq(conversationId),
                letter.isDeleted.eq(false)
            )
            .orderBy(letter.createdAt.asc())
            .fetch()
    }

    override fun findFirstByConversationIdOrderByCreatedAtDesc(conversationId: Long): Letter? {
        return queryFactory
            .selectFrom(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .innerJoin(letter.conversation)
            .where(
                letter.conversation.id.eq(conversationId),
                letter.isDeleted.eq(false)
            )
            .orderBy(letter.createdAt.desc())
            .fetchFirst()
    }

    override fun findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId: Long, conversationId: Long): Letter? {
        return queryFactory
            .selectFrom(letter)
            .innerJoin(letter.user)
            .innerJoin(letter.conversation)
            .where(
                letter.user.id.eq(userId),
                letter.conversation.id.eq(conversationId),
                letter.isDeleted.eq(false)
            )
            .orderBy(letter.createdAt.desc())
            .fetchFirst()
    }

    override fun countByConversationId(conversationId: Long): Int {
        logger.info("Counting letters for conversationId: {}", conversationId)
        
        val count = queryFactory
            .select(letter.count())
            .from(letter)
            .where(
                letter.conversation.id.eq(conversationId),
                letter.isDeleted.eq(false)
            )
            .fetchOne() ?: 0L
            
        logger.info("Found {} letters for conversationId: {}", count, conversationId)
        return count.toInt()
    }

    override fun findLettersByCountryAndUserGenderOrderByCreatedAtAsc(
        countryCode: String,
        gender: Gender
    ): List<Letter> {
        logger.info("Finding letters by country: $countryCode and gender: $gender ordered by createAt asc")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.user.gender.eq(gender),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.asc())
            .fetch()
            .also { logger.info("Found ${it.size} letters") }
    }

    override fun findLettersByCountryOrderByCreatedAtAsc(countryCode: String): List<Letter> {
        logger.info("Finding letters by country: $countryCode (oldest first)")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.asc())
            .fetch()
            .also { logger.info("Found ${it.size} letters") }
    }

    // conversation이 null인 편지만 조회하는 메서드들 (답장 가능한 편지)
    override fun findAvailableLettersByCountryAndUserGenderOrderByCreatedAtDesc(
        countryCode: String,
        gender: Gender
    ): List<Letter> {
        logger.info("Finding available letters by country: $countryCode and gender: $gender")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.conversation.isNull, // conversation이 null인 편지만
                letter.user.gender.eq(gender),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.desc())
            .fetch()
            .also { logger.info("Found ${it.size} available letters") }
    }

    override fun findAvailableLettersByCountryOrderByCreatedAtDesc(countryCode: String): List<Letter> {
        logger.info("Finding available letters by country: $countryCode")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.conversation.isNull, // conversation이 null인 편지만
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.desc())
            .fetch()
            .also { logger.info("Found ${it.size} available letters") }
    }

    override fun findAvailableLettersByCountryAndUserGenderOrderByCreatedAtAsc(
        countryCode: String,
        gender: Gender
    ): List<Letter> {
        logger.info("Finding available letters by country: $countryCode and gender: $gender (oldest first)")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.conversation.isNull, // conversation이 null인 편지만
                letter.user.gender.eq(gender),
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.asc())
            .fetch()
            .also { logger.info("Found ${it.size} available letters") }
    }

    override fun findAvailableLettersByCountryOrderByCreatedAtAsc(countryCode: String): List<Letter> {
        logger.info("Finding available letters by country: $countryCode (oldest first)")
        
        return queryFactory
            .selectDistinct(letter)
            .from(letter)
            .innerJoin(letter.user)
            .fetchJoin()
            .leftJoin(letter.tags)
            .fetchJoin()
            .where(
                letter.isPublic.eq(true),
                letter.isReply.eq(false),
                letter.isDeleted.eq(false),
                letter.conversation.isNull, // conversation이 null인 편지만
                countryCodeCondition(countryCode)
            )
            .orderBy(letter.createdAt.asc())
            .fetch()
            .also { logger.info("Found ${it.size} available letters") }
    }
} 