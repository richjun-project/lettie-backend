package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.conversation.dto.*
import com.richjun.dearglobe.domain.letter.Letter
import com.richjun.dearglobe.domain.letter.LetterRepository
import com.richjun.dearglobe.domain.notification.Notification
import com.richjun.dearglobe.domain.notification.NotificationRepository
import com.richjun.dearglobe.domain.notification.NotificationType
import com.richjun.dearglobe.domain.user.BlockedUser
import com.richjun.dearglobe.domain.user.BlockedUserRepository
import com.richjun.dearglobe.domain.user.ContactInfo
import com.richjun.dearglobe.domain.user.ContactInfoRepository
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.ForbiddenException
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ConversationService(
    private val conversationRepository: ConversationRepository,
    private val letterRepository: LetterRepository,
    private val userRepository: UserRepository,
    private val contactInfoRepository: ContactInfoRepository,
    private val notificationRepository: NotificationRepository,
    private val blockedUserRepository: BlockedUserRepository
) {

    @Transactional(readOnly = true)
    fun getConversations(email: String): List<ConversationResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversations = conversationRepository.findByUserIdOrderByUpdatedAtDesc(user.id)
        
        return conversations.map { conversation ->
            val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
            val lastLetter = letterRepository.findFirstByConversationIdOrderByCreatedAtDesc(conversation.id)
            
            ConversationResponse(
                id = conversation.id,
                partnerId = partner.id,
                partnerName = partner.nickname,
                partnerGender = partner.gender?.name?.lowercase() ?: "unknown",
                partnerAge = partner.age,
                partnerCountry = getCountryFromLetter(partner.id, conversation.id),
                partnerFlag = getCountryFlagFromLetter(partner.id, conversation.id),
                partnerOccupation = getOccupationFromLetter(partner.id, conversation.id),
                partnerProfileImage = partner.profileImageUrl,
                lastLetterTitle = lastLetter?.title ?: "",
                lastLetterDate = lastLetter?.createdAt ?: LocalDateTime.now(),
                exchangeCount = conversation.exchangeCount,
                contactExchangeStatus = getContactExchangeStatusForUser(conversation, user.id),
                isBlocked = conversation.isBlocked
            )
        }
    }

    @Transactional(readOnly = true)
    fun getConversationDetail(email: String, conversationId: Long): ConversationDetailResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        val letters = letterRepository.findByConversationIdOrderByCreatedAtAsc(conversation.id)
        
        return ConversationDetailResponse(
            id = conversation.id,
            partnerId = partner.id,
            partnerName = partner.nickname,
            partnerGender = partner.gender?.name?.lowercase() ?: "unknown",
            partnerAge = partner.age,
            partnerCountry = getCountryFromLetter(partner.id, conversation.id),
            partnerFlag = getCountryFlagFromLetter(partner.id, conversation.id),
            partnerOccupation = getOccupationFromLetter(partner.id, conversation.id),
            partnerProfileImage = partner.profileImageUrl,
            letters = letters.map { letter ->
                ConversationLetterResponse(
                    id = letter.id,
                    title = letter.title,
                    content = letter.content,
                    senderId = letter.user.id,
                    senderName = letter.user.nickname,
                    createdAt = letter.createdAt
                )
            },
            exchangeCount = conversation.exchangeCount,
            contactExchangeStatus = getContactExchangeStatusForUser(conversation, user.id),
            isBlocked = conversation.isBlocked
        )
    }

    @Transactional
    fun requestContactExchange(email: String, request: ContactExchangeRequest): ContactExchangeStatusResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(request.conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        if (conversation.exchangeCount < 5) {
            throw ForbiddenException("연락처 교환은 5번 이상 편지를 주고받은 후에 가능합니다")
        }
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        
        // 사용자 연락처 정보 저장 또는 업데이트
        var contactInfo = contactInfoRepository.findByUserId(user.id)
        if (contactInfo == null) {
            contactInfo = ContactInfo(
                user = user,
                email = request.email,
                messenger = request.messenger
            )
            contactInfoRepository.save(contactInfo)
        } else {
            contactInfo.email = request.email ?: contactInfo.email
            contactInfo.messenger = request.messenger ?: contactInfo.messenger
            contactInfoRepository.save(contactInfo)
        }
        
        // 대화의 연락처 교환 상태 업데이트
        if (conversation.user.id == user.id) {
            conversation.contactExchangeStatus = 
                if (conversation.contactExchangeStatus == ContactExchangeStatus.RECEIVED) 
                    ContactExchangeStatus.APPROVED 
                else 
                    ContactExchangeStatus.REQUESTED
            conversation.userContactShared = true
        } else {
            conversation.contactExchangeStatus = 
                if (conversation.contactExchangeStatus == ContactExchangeStatus.REQUESTED) 
                    ContactExchangeStatus.APPROVED 
                else 
                    ContactExchangeStatus.RECEIVED
            conversation.partnerContactShared = true
        }
        
        // 상대방에게 알림 생성
        if (conversation.contactExchangeStatus != ContactExchangeStatus.APPROVED) {
            val notification = Notification(
                user = partner,
                title = "연락처 교환 요청",
                content = "${user.nickname}님이 연락처 교환을 요청했습니다.",
                type = NotificationType.CONTACT_EXCHANGE_REQUEST,
                referenceId = conversation.id
            )
            notificationRepository.save(notification)
        } else {
            val notification = Notification(
                user = partner,
                title = "연락처 교환 승인",
                content = "${user.nickname}님과 연락처 교환이 완료되었습니다.",
                type = NotificationType.CONTACT_EXCHANGE_APPROVED,
                referenceId = conversation.id
            )
            notificationRepository.save(notification)
        }
        
        return ContactExchangeStatusResponse(
            conversationId = conversation.id,
            status = conversation.contactExchangeStatus
        )
    }

    @Transactional
    fun handleContactExchangeAction(email: String, request: ContactExchangeActionRequest): ContactExchangeStatusResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(request.conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        val userIsConversationInitiator = conversation.user.id == user.id
        val partner = if (userIsConversationInitiator) conversation.partner else conversation.user
        
        // 현재 상태 확인
        val currentStatus = conversation.contactExchangeStatus
        if ((userIsConversationInitiator && currentStatus != ContactExchangeStatus.RECEIVED) ||
            (!userIsConversationInitiator && currentStatus != ContactExchangeStatus.REQUESTED)) {
            throw ForbiddenException("처리할 연락처 교환 요청이 없습니다")
        }
        
        when (request.action) {
            ContactExchangeAction.ACCEPT -> {
                // 사용자 연락처 정보 저장 또는 업데이트
                var contactInfo = contactInfoRepository.findByUserId(user.id)
                if (contactInfo == null) {
                    contactInfo = ContactInfo(
                        user = user,
                        email = request.email,
                        messenger = request.messenger
                    )
                    contactInfoRepository.save(contactInfo)
                } else {
                    contactInfo.email = request.email ?: contactInfo.email
                    contactInfo.messenger = request.messenger ?: contactInfo.messenger
                    contactInfoRepository.save(contactInfo)
                }
                
                // 대화의 연락처 교환 상태 업데이트
                conversation.contactExchangeStatus = ContactExchangeStatus.APPROVED
                if (userIsConversationInitiator) {
                    conversation.userContactShared = true
                } else {
                    conversation.partnerContactShared = true
                }
                
                // 상대방에게 알림 생성
                val notification = Notification(
                    user = partner,
                    title = "연락처 교환 승인",
                    content = "${user.nickname}님이 연락처 교환 요청을 수락했습니다.",
                    type = NotificationType.CONTACT_EXCHANGE_APPROVED,
                    referenceId = conversation.id
                )
                notificationRepository.save(notification)
            }
            ContactExchangeAction.REJECT -> {
                // 대화의 연락처 교환 상태 업데이트
                conversation.contactExchangeStatus = ContactExchangeStatus.ELIGIBLE
                if (userIsConversationInitiator) {
                    conversation.partnerContactShared = false
                } else {
                    conversation.userContactShared = false
                }
                
                // 상대방에게 알림 생성
                val notification = Notification(
                    user = partner,
                    title = "연락처 교환 거절",
                    content = "${user.nickname}님이 연락처 교환 요청을 거절했습니다.",
                    type = NotificationType.CONTACT_EXCHANGE_REJECTED,
                    referenceId = conversation.id
                )
                notificationRepository.save(notification)
            }
        }
        
        return ContactExchangeStatusResponse(
            conversationId = conversation.id,
            status = conversation.contactExchangeStatus
        )
    }

    @Transactional(readOnly = true)
    fun getContactExchangeInfo(email: String, conversationId: Long): ContactExchangeResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        if (conversation.contactExchangeStatus != ContactExchangeStatus.APPROVED) {
            return ContactExchangeResponse(
                contactExchangeStatus = conversation.contactExchangeStatus,
                partnerEmail = null,
                partnerMessenger = null
            )
        }
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        val partnerContactInfo = contactInfoRepository.findByUserId(partner.id)
        
        return ContactExchangeResponse(
            contactExchangeStatus = conversation.contactExchangeStatus,
            partnerEmail = partnerContactInfo?.email,
            partnerMessenger = partnerContactInfo?.messenger
        )
    }

    @Transactional
    fun blockUser(email: String, request: BlockConversationRequest) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(request.conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        
        // 대화를 차단 상태로 변경
        conversation.isBlocked = true
        conversation.blockedBy = user.id
        conversationRepository.save(conversation)
        
        // 차단 목록에 추가
        val blockedUser = BlockedUser(
            user = user,
            blockedUser = partner,
            reason = request.reason
        )
        blockedUserRepository.save(blockedUser)
    }

    @Transactional
    fun unblockUser(email: String, conversationId: Long) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        if (!conversation.isBlocked || conversation.blockedBy != user.id) {
            throw ForbiddenException("차단된 대화가 아니거나 차단한 사용자가 아닙니다")
        }
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        
        // 대화의 차단 상태 해제
        conversation.isBlocked = false
        conversation.blockedBy = null
        conversationRepository.save(conversation)
        
        // 차단 목록에서 제거
        blockedUserRepository.deleteByUserIdAndBlockedUserId(user.id, partner.id)
    }

    @Transactional
    fun deleteConversation(email: String, conversationId: Long) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
        
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
        
        // 실제로는 대화를 삭제하지 않고 사용자에게 보이지 않도록 처리하는 로직 필요
        // 여기서는 예시로 삭제 로직 구현
        conversationRepository.delete(conversation)
    }
    
    // 헬퍼 메서드
    private fun getContactExchangeStatusForUser(conversation: Conversation, userId: Long): ContactExchangeStatus {
        return when (conversation.contactExchangeStatus) {
            ContactExchangeStatus.REQUESTED -> {
                if (conversation.user.id == userId) ContactExchangeStatus.REQUESTED else ContactExchangeStatus.RECEIVED
            }
            ContactExchangeStatus.RECEIVED -> {
                if (conversation.user.id == userId) ContactExchangeStatus.RECEIVED else ContactExchangeStatus.REQUESTED
            }
            else -> conversation.contactExchangeStatus
        }
    }
    
    private fun getCountryFromLetter(userId: Long, conversationId: Long): String {
        val letter = letterRepository.findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId, conversationId)
        return letter?.country ?: "Unknown"
    }
    
    private fun getCountryFlagFromLetter(userId: Long, conversationId: Long): String {
        val letter = letterRepository.findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId, conversationId)
        return letter?.countryFlag ?: "🌍"
    }
    
    private fun getOccupationFromLetter(userId: Long, conversationId: Long): String {
        val letter = letterRepository.findFirstByUserIdAndConversationIdOrderByCreatedAtDesc(userId, conversationId)
        return letter?.occupation ?: "Unknown"
    }
} 