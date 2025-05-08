package com.richjun.dearglobe.domain.conversation

interface ConversationRepositoryCustom {
    fun findByUserIdOrderByUpdatedAtDesc(userId: Long): List<Conversation>
    fun findByIdAndUserId(id: Long, userId: Long): Conversation?
    fun findByUserIdAndPartnerId(userId1: Long, userId2: Long): Conversation?
} 