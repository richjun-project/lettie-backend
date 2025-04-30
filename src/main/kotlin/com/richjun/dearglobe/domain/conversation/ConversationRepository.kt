package com.richjun.dearglobe.domain.conversation

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface ConversationRepository : JpaRepository<Conversation, Long> {
    
    @Query("SELECT c FROM Conversation c WHERE (c.user.id = :userId OR c.partner.id = :userId) ORDER BY c.updatedAt DESC")
    fun findByUserIdOrderByUpdatedAtDesc(@Param("userId") userId: Long): List<Conversation>
    
    @Query("SELECT c FROM Conversation c WHERE (c.user.id = :userId1 AND c.partner.id = :userId2) OR (c.user.id = :userId2 AND c.partner.id = :userId1)")
    fun findByUserIdAndPartnerId(@Param("userId1") userId1: Long, @Param("userId2") userId2: Long): Conversation?
    
    @Query("SELECT c FROM Conversation c WHERE c.id = :conversationId AND (c.user.id = :userId OR c.partner.id = :userId)")
    fun findByIdAndUserId(@Param("conversationId") conversationId: Long, @Param("userId") userId: Long): Conversation?
    
    @Query("SELECT COUNT(c) > 0 FROM Conversation c WHERE c.id = :conversationId")
    override fun existsById(@Param("conversationId") conversationId: Long): Boolean
} 