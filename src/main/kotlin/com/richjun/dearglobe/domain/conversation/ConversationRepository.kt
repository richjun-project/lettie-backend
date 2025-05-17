package com.richjun.dearglobe.domain.conversation

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ConversationRepository : JpaRepository<Conversation, Long>, ConversationRepositoryCustom {
    override fun findByUserIdOrderByUpdatedAtDesc(userId: Long): List<Conversation>

    // 사용자와 상대방 사이의 대화를 찾음
    override fun findByUserIdAndPartnerId(userId: Long, partnerId: Long): Conversation?

    // 특정 대화를 찾고 접근 권한을 확인함
    override fun findByIdAndUserId(id: Long, userId: Long): Conversation?

    // 사용자가 참여한 모든 대화를 찾음 (사용자가 user이거나 partner인 경우)
    fun findByUserIdOrPartnerId(userId: Long, partnerId: Long): List<Conversation>
} 