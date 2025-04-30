package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.conversation.dto.*
import com.richjun.dearglobe.domain.letter.LetterRepository
import com.richjun.dearglobe.domain.notification.Notification
import com.richjun.dearglobe.domain.notification.NotificationRepository
import com.richjun.dearglobe.domain.notification.NotificationType
import com.richjun.dearglobe.domain.user.BlockedUser
import com.richjun.dearglobe.domain.user.BlockedUserRepository
import com.richjun.dearglobe.domain.user.ContactInfo
import com.richjun.dearglobe.domain.user.ContactInfoRepository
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
    private val blockedUserRepository: BlockedUserRepository,
    private val applicationContext: org.springframework.context.ApplicationContext
) {

    @Transactional(readOnly = true)
    fun getConversations(email: String): List<ConversationResponse> {
        println("=== 대화 목록 조회 시작 ===")
        println("사용자 이메일: $email")
        println("현재 시스템 시간: ${LocalDateTime.now()}")
        
        val user = userRepository.findByEmail(email)
        if (user == null) {
            println("사용자를 찾을 수 없음: $email")
            throw NotFoundException("사용자를 찾을 수 없습니다")
        }
        println("사용자 ID: ${user.id}")
        
        // 사용자의 대화 목록 직접 조회 (ID로 조회)
        println("=== 직접 ID로 대화 조회 시도 ===")
        val conversation4 = conversationRepository.findById(4L).orElse(null)
        if (conversation4 != null) {
            println("대화 ID 4 존재: 사용자=${conversation4.user.id}, 상대방=${conversation4.partner.id}, 생성일=${conversation4.createdAt}, 업데이트일=${conversation4.updatedAt}")
        } else {
            println("대화 ID 4가 존재하지 않음")
        }
        
        // 추가 방법: 네이티브 SQL 사용 (미래 날짜 문제 해결)
        println("=== 네이티브 SQL로 대화 직접 조회 ===")
        try {
            val entityManager = applicationContext.getBean(jakarta.persistence.EntityManager::class.java)
            val nativeQuery = entityManager.createNativeQuery(
                "SELECT * FROM conversations WHERE id = 4", 
                Conversation::class.java
            )
            val result = nativeQuery.resultList
            println("네이티브 쿼리 결과 수: ${result.size}")
            
            if (result.isNotEmpty()) {
                val conv = result[0] as Conversation
                println("네이티브 쿼리로 찾은 대화: ID=${conv.id}, 사용자=${conv.user.id}, 상대방=${conv.partner.id}")
            }
            
            // 특정 사용자 ID로 대화 조회
            val userConvQuery = entityManager.createNativeQuery(
                "SELECT * FROM conversations WHERE user_id = :userId OR partner_id = :userId", 
                Conversation::class.java
            )
            userConvQuery.setParameter("userId", user.id)
            val userConvs = userConvQuery.resultList
            
            println("사용자 ID ${user.id}의 대화 수 (네이티브): ${userConvs.size}")
            
            if (userConvs.isNotEmpty()) {
                // 네이티브 쿼리로 찾은 대화 반환
                return userConvs.map { conversation ->
                    mapConversationToResponse(conversation as Conversation, user)
                }
            }
        } catch (e: Exception) {
            println("네이티브 쿼리 실행 오류: ${e.message}")
            e.printStackTrace()
        }
        
        // 사용자의 대화 목록 조회
        val conversations = conversationRepository.findByUserIdOrderByUpdatedAtDesc(user.id)
        println("조회된 대화 수: ${conversations.size}")
        
        conversations.forEach { c ->
            println("대화 ID: ${c.id}, 사용자: ${c.user.id}, 상대방: ${c.partner.id}, " +
                    "생성일: ${c.createdAt}, 업데이트일: ${c.updatedAt}, " +
                    "차단여부: ${c.isBlocked}")
        }
        
        // partner가 user 또는 user가 partner인 모든 대화 조회 (추가 확인)
        if (conversations.isEmpty()) {
            println("일반 조회로 대화를 찾을 수 없음. 다른 방법으로 시도 중...")
            
            // 직접 SQL 쿼리로 대화 조회
            val entityManager = applicationContext.getBean(jakarta.persistence.EntityManager::class.java)
            try {
                val query = entityManager.createQuery(
                    "SELECT c FROM Conversation c WHERE c.user.id = :userId OR c.partner.id = :userId ORDER BY c.updatedAt DESC",
                    Conversation::class.java
                )
                query.setParameter("userId", user.id)
                val alternativeConversations = query.resultList
                println("대체 방법으로 조회된 대화 수: ${alternativeConversations.size}")
                
                if (alternativeConversations.isNotEmpty()) {
                    return alternativeConversations.map { conversation ->
                        mapConversationToResponse(conversation, user)
                    }
                }
            } catch (e: Exception) {
                println("대체 쿼리 실행 중 오류 발생: ${e.message}")
                e.printStackTrace()
            }
            
            // 편지에서 대화 ID 조회
            println("편지 정보를 통해 대화를 찾는 중...")
            val letters = letterRepository.findByUserId(user.id)
            println("사용자의 편지 수: ${letters.size}")
            
            val conversationIds = letters
                .filter { it.conversation != null }
                .map { it.conversation!!.id }
                .distinct()
            
            println("편지에서 추출한 대화 ID: $conversationIds")
            
            if (conversationIds.isNotEmpty()) {
                val conversationsFromLetters = conversationRepository.findAllById(conversationIds)
                println("편지에서 찾은 대화 수: ${conversationsFromLetters.size}")
                
                return conversationsFromLetters.map { conversation ->
                    mapConversationToResponse(conversation, user)
                }
            }
        }
        
        // 정상적으로 대화가 조회된 경우
        return conversations.map { conversation ->
            mapConversationToResponse(conversation, user)
        }
    }

    @Transactional(readOnly = true)
    fun getConversationDetail(email: String, conversationId: Long): ConversationDetailResponse {
        println("=== 대화 상세 조회 시작 ===")
        println("사용자 이메일: $email")
        println("대화 ID: $conversationId")
        
        val user = userRepository.findByEmail(email)
        if (user == null) {
            println("사용자를 찾을 수 없음: $email")
            throw NotFoundException("사용자를 찾을 수 없습니다")
        }
        println("사용자 ID: ${user.id}")
        
        // 대화 조회 시도
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
        if (conversation == null) {
            println("대화를 찾을 수 없음. 사용자 ID: ${user.id}, 대화 ID: $conversationId")
            
            // 대화가 존재하는지 추가 확인
            val exists = conversationRepository.existsById(conversationId)
            if (exists) {
                println("대화는 존재하지만 사용자가 참여자가 아님")
                throw ForbiddenException("해당 대화에 접근할 권한이 없습니다")
            } else {
                println("대화 자체가 존재하지 않음")
                throw NotFoundException("대화를 찾을 수 없습니다 (ID: $conversationId)")
            }
        }
        
        println("대화 찾음. 대화 ID: ${conversation.id}")
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        println("상대방 ID: ${partner.id}, 이름: ${partner.nickname}")
        
        // 편지 목록 조회
        val letters = letterRepository.findByConversationIdOrderByCreatedAtAsc(conversation.id)
        println("대화에 포함된 편지 수: ${letters.size}")
        
        return ConversationDetailResponse(
            id = conversation.id,
            partnerId = partner.id,
            partnerName = partner.nickname,
            partnerGender = partner.gender?.name?.lowercase() ?: "unknown",
            partnerAge = partner.age,
            partnerCountryCode = getCountryCodeFromLetter(partner.id, conversation.id),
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
    fun handleContactExchangeAction(
        email: String,
        request: ContactExchangeActionRequest
    ): ContactExchangeStatusResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findByIdAndUserId(request.conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")

        val userIsConversationInitiator = conversation.user.id == user.id
        val partner = if (userIsConversationInitiator) conversation.partner else conversation.user

        // 현재 상태 확인
        val currentStatus = conversation.contactExchangeStatus
        if ((userIsConversationInitiator && currentStatus != ContactExchangeStatus.RECEIVED) ||
            (!userIsConversationInitiator && currentStatus != ContactExchangeStatus.REQUESTED)
        ) {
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

    private fun getCountryCodeFromLetter(userId: Long, conversationId: Long): String {
        val user = userRepository.findById(userId).orElse(null)
        return user?.countryCode ?: "Unknown"
    }


    private fun getOccupationFromLetter(userId: Long, conversationId: Long): String {
        val user = userRepository.findById(userId).orElse(null)
        return user?.occupation ?: "Unknown"
    }

    private fun mapConversationToResponse(conversation: Conversation, user: com.richjun.dearglobe.domain.user.User): ConversationResponse {
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        val lastLetter = letterRepository.findFirstByConversationIdOrderByCreatedAtDesc(conversation.id)
        
        return ConversationResponse(
            id = conversation.id,
            partnerId = partner.id,
            partnerName = partner.nickname,
            partnerGender = partner.gender?.name?.lowercase() ?: "unknown",
            partnerAge = partner.age,
            partnerCountryCode = getCountryCodeFromLetter(partner.id, conversation.id),
            partnerOccupation = getOccupationFromLetter(partner.id, conversation.id),
            partnerProfileImage = partner.profileImageUrl,
            lastLetterTitle = lastLetter?.title ?: "",
            lastLetterDate = lastLetter?.createdAt ?: LocalDateTime.now(),
            exchangeCount = conversation.exchangeCount,
            contactExchangeStatus = getContactExchangeStatusForUser(conversation, user.id),
            isBlocked = conversation.isBlocked
        )
    }

    @Transactional(readOnly = true)
    fun getConversationById(email: String, conversationId: Long): ConversationDetailResponse {
        println("=== ID로 직접 대화 조회 시작 ===")
        println("사용자 이메일: $email")
        println("대화 ID: $conversationId")
        println("현재 시스템 시간: ${LocalDateTime.now()}")
        
        val user = userRepository.findByEmail(email)
        if (user == null) {
            println("사용자를 찾을 수 없음: $email")
            throw NotFoundException("사용자를 찾을 수 없습니다")
        }
        println("사용자 ID: ${user.id}")
        
        // 직접 ID로 조회 (사용자 권한 체크 없이)
        val conversation = conversationRepository.findById(conversationId)
            .orElseThrow { 
                println("대화를 찾을 수 없음 (ID: $conversationId)")
                NotFoundException("대화를 찾을 수 없습니다 (ID: $conversationId)") 
            }
        
        println("대화 찾음. 대화 ID: ${conversation.id}")
        println("대화 정보: 사용자=${conversation.user.id}, 상대방=${conversation.partner.id}, " +
                "생성일=${conversation.createdAt}, 업데이트일=${conversation.updatedAt}")
        
        // 네이티브 쿼리로 편지 목록 조회
        println("=== 네이티브 쿼리로 편지 조회 ===")
        val letters = try {
            val entityManager = applicationContext.getBean(jakarta.persistence.EntityManager::class.java)
            val nativeQuery = entityManager.createNativeQuery(
                "SELECT * FROM letters WHERE conversation_id = :conversationId ORDER BY created_at ASC",
                com.richjun.dearglobe.domain.letter.Letter::class.java
            )
            nativeQuery.setParameter("conversationId", conversationId)
            nativeQuery.resultList as List<com.richjun.dearglobe.domain.letter.Letter>
        } catch (e: Exception) {
            println("네이티브 쿼리 실행 오류: ${e.message}")
            e.printStackTrace()
            // 실패 시 기본 방법으로 조회
            letterRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
        }
        
        println("대화에 포함된 편지 수: ${letters.size}")
        
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        return ConversationDetailResponse(
            id = conversation.id,
            partnerId = partner.id,
            partnerName = partner.nickname,
            partnerGender = partner.gender?.name?.lowercase() ?: "unknown",
            partnerAge = partner.age,
            partnerCountryCode = getCountryCodeFromLetter(partner.id, conversation.id),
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
} 