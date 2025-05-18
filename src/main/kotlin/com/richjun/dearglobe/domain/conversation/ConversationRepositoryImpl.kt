package com.richjun.dearglobe.domain.conversation

import com.querydsl.jpa.impl.JPAQueryFactory
import com.richjun.dearglobe.domain.user.QUser
import org.springframework.stereotype.Repository

@Repository
class ConversationRepositoryImpl(
    private val queryFactory: JPAQueryFactory
) : ConversationRepositoryCustom {

    private val conversation = QConversation.conversation
    private val user = QUser.user
    private val partner = QUser.user.`as`("partner")

    override fun findByUserIdOrderByUpdatedAtDesc(userId: Long): List<Conversation> {
        return queryFactory
            .selectFrom(conversation)
            .innerJoin(conversation.user)
            .fetchJoin()
            .innerJoin(conversation.partner)
            .fetchJoin()
            .where(
                conversation.user.id.eq(userId).or(conversation.partner.id.eq(userId)),
                conversation.isDeleted.eq(false)
            )
            .orderBy(conversation.updatedAt.desc())
            .fetch()
    }

    override fun findByIdAndUserId(id: Long, userId: Long): Conversation? {
        return queryFactory
            .selectFrom(conversation)
            .innerJoin(conversation.user)
            .fetchJoin()
            .innerJoin(conversation.partner)
            .fetchJoin()
            .where(
                conversation.id.eq(id),
                conversation.user.id.eq(userId).or(conversation.partner.id.eq(userId)),
                conversation.isDeleted.eq(false)
            )
            .fetchOne()
    }

    override fun findByUserIdAndPartnerId(userId1: Long, userId2: Long): Conversation? {
        return queryFactory
            .selectFrom(conversation)
            .innerJoin(conversation.user)
            .fetchJoin()
            .innerJoin(conversation.partner)
            .fetchJoin()
            .where(
                conversation.user.id.eq(userId1).and(conversation.partner.id.eq(userId2))
                    .or(conversation.user.id.eq(userId2).and(conversation.partner.id.eq(userId1))),
                conversation.isDeleted.eq(false)
            )
            .fetchOne()
    }
} 