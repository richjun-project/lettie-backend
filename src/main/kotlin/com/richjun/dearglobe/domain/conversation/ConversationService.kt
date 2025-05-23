package com.richjun.dearglobe.domain.conversation

import com.richjun.dearglobe.domain.block.BlockedUser
import com.richjun.dearglobe.domain.conversation.dto.*
import com.richjun.dearglobe.domain.letter.LetterRepository
import com.richjun.dearglobe.domain.notification.Notification
import com.richjun.dearglobe.domain.notification.NotificationRepository
import com.richjun.dearglobe.domain.notification.NotificationService
import com.richjun.dearglobe.domain.notification.NotificationType
import com.richjun.dearglobe.domain.report.ReportService
import com.richjun.dearglobe.domain.user.*
import com.richjun.dearglobe.global.exception.ForbiddenException
import com.richjun.dearglobe.global.exception.NotFoundException
import com.richjun.dearglobe.global.firebase.FCMService
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import com.richjun.dearglobe.domain.block.BlockedUserRepository
import com.richjun.dearglobe.domain.user.block.BlockedUserService
import com.richjun.dearglobe.domain.user.block.BlockResponse
import com.richjun.dearglobe.domain.conversation.block.BlockConversationRequest

@Service
class ConversationService(
    private val conversationRepository: ConversationRepository,
    private val letterRepository: LetterRepository,
    private val userRepository: UserRepository,
    private val contactInfoRepository: ContactInfoRepository,
    private val notificationRepository: NotificationRepository,
    private val blockedUserRepository: BlockedUserRepository,
    private val blockedUserService: BlockedUserService,
    private val reportService: ReportService,
    private val applicationContext: ApplicationContext,
    private val fcmService: FCMService,
    private val notificationService: NotificationService
) {

    @Transactional(readOnly = true)
    fun getConversations(email: String): List<ConversationResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        // 차단한 사용자 ID 목록 가져오기
        val blockedUserIds = blockedUserService.getBlockedUserIds(user.id)

        // 신고한 사용자 ID 목록 가져오기
        val reportedUserIds = reportService.getReportedUserIds(user.id)

        // 차단 또는 신고한 사용자 ID 목록 (중복 제거)
        val excludedUserIds = (blockedUserIds + reportedUserIds).toSet()

        // 사용자의 모든 대화 가져오기
        val allConversations = conversationRepository.findByUserIdOrderByUpdatedAtDesc(user.id)

        // 차단 또는 신고한 사용자와의 대화 필터링
        val filteredConversations = allConversations.filter { conversation ->
            val partnerId = if (conversation.user.id == user.id)
                conversation.partner.id
            else
                conversation.user.id

            !excludedUserIds.contains(partnerId)
        }

        return filteredConversations.map { conversation ->
            mapConversationToResponse(conversation, user)
        }
    }

    @Transactional(readOnly = true)
    fun getConversationDetail(email: String, conversationId: Long): ConversationDetailResponse {
        println("=== 대화 상세 조회 시작 ===")
        println("사용자 이메일: $email")
        println("대화 ID: $conversationId")

        val user = userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")

        println("대화 찾음. 대화 ID: ${conversation.id}")
        val partner = if (conversation.user.id == user.id) conversation?.partner else conversation?.user
        println("상대방 ID: ${partner.id}, 이름: ${partner.nickname}")

        // 편지 목록 조회
        val letters = letterRepository.findByConversationIdOrderByCreatedAtAsc(conversation.id)
        println("대화에 포함된 편지 수: ${letters.size}")

        return ConversationDetailResponse(
            id = conversation.id,
            userId = conversation.user.id,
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
            requesterId = conversation.requesterId,
            isBlocked = conversation.isBlocked
        )
    }

    @Transactional
    fun requestContactExchange(email: String, request: ContactExchangeRequest): ContactExchangeStatusResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findById(request.conversationId)
            .orElseThrow { NotFoundException("대화를 찾을 수 없습니다") }

        // 현재 사용자가 대화 참여자인지 확인
        if (conversation.user.id != user.id && conversation.partner.id != user.id) {
            throw ForbiddenException("해당 대화에 참여하고 있지 않습니다.")
        }

        // 편지 교환 횟수 확인
        if (conversation.exchangeCount < 5) {
            throw ForbiddenException("연락처 교환은 5번 이상 편지를 주고받은 후에 가능합니다.")
        }

        // 사용자 연락처 정보 저장/업데이트
        val contactInfo = contactInfoRepository.findByUserId(user.id) ?: ContactInfo(
            user = user,
            email = request.email,
            messenger = request.messenger,
            message = request.message
        ).also {
            contactInfoRepository.save(it)
        }

        // 이미 존재하는 경우 업데이트
        if (contactInfo.user.id == user.id) {  // 기존 연락처 정보가 있는 경우
            contactInfo.email = request.email ?: contactInfo.email
            contactInfo.messenger = request.messenger ?: contactInfo.messenger
            contactInfo.message = request.message ?: contactInfo.message
            contactInfoRepository.save(contactInfo)
        }

        // 상대방 참조 (알림 전송용)
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user

        // 상태 업데이트 로직
        when (conversation.contactExchangeStatus) {
            null, ContactExchangeStatus.ELIGIBLE, ContactExchangeStatus.REJECTED -> {
                // 첫 요청 상태로 변경
                conversation.contactExchangeStatus = ContactExchangeStatus.REQUESTED
                conversation.requesterId = user.id
                
                // 요청자의 연락처 공유 상태 업데이트
                updateContactShared(conversation, user.id, true)
                
                // 상대방에게 알림 전송
                sendNotification(
                    partner, 
                    user, 
                    "연락처 교환 요청", 
                    "${user.nickname}님이 연락처 교환을 요청했습니다.", 
                    NotificationType.CONTACT_EXCHANGE_REQUEST,
                    conversation.id
                )
            }
            
            ContactExchangeStatus.REQUESTED -> {
                if (conversation.requesterId == user.id) {
                    // 이미 자신이 요청한 경우
                    throw IllegalStateException("이미 연락처 교환을 요청했습니다.")
                } else {
                    // 상대방이 요청한 것을 수락하는 경우
                    conversation.contactExchangeStatus = ContactExchangeStatus.APPROVED
                    
                    // 수락자(현재 사용자)의 연락처 공유 상태 업데이트
                    updateContactShared(conversation, user.id, true)
                    
                    // 상호 알림 전송
                    val requester = userRepository.findById(conversation.requesterId!!)
                        .orElseThrow { NotFoundException("요청자를 찾을 수 없습니다.") }
                    
                    // 요청자에게 알림
                    sendNotification(
                        requester,
                        user,
                        "연락처 교환 완료",
                        "${user.nickname}님이 연락처 교환 요청을 수락했습니다.",
                        NotificationType.CONTACT_EXCHANGE_APPROVED,
                        conversation.id
                    )
                    
                    // 수락자(자신)에게도 알림
                    sendNotification(
                        user,
                        requester,
                        "연락처 교환 완료",
                        "${requester.nickname}님과의 연락처 교환이 완료되었습니다.",
                        NotificationType.CONTACT_EXCHANGE_APPROVED,
                        conversation.id
                    )
                }
            }
            
            ContactExchangeStatus.APPROVED -> {
                throw IllegalStateException("이미 연락처 교환이 완료되었습니다.")
            }
            
            ContactExchangeStatus.NOT_ELIGIBLE -> {
                throw ForbiddenException("연락처 교환 조건을 만족하지 못했습니다.")
            }
            
            else -> { // RECEIVED 또는 나중에 추가될 수 있는 상태 처리
                throw IllegalStateException("처리할 수 없는 상태입니다: ${conversation.contactExchangeStatus}")
            }
        }
        
        conversationRepository.save(conversation)
        
        return ContactExchangeStatusResponse(
            conversationId = conversation.id,
            requesterId = conversation.requesterId,
            status = conversation.contactExchangeStatus ?: ContactExchangeStatus.ELIGIBLE
        )
    }
    
    /**
     * 사용자 ID에 따라 연락처 공유 상태를 업데이트하는 헬퍼 메소드
     */
    private fun updateContactShared(conversation: Conversation, userId: Long, shared: Boolean) {
        if (conversation.user.id == userId) {
            conversation.userContactShared = shared
        } else if (conversation.partner.id == userId) {
            conversation.partnerContactShared = shared
        }
    }
    
    /**
     * 알림 생성 및 FCM 전송을 처리하는 헬퍼 메소드
     */
    private fun sendNotification(
        receiver: User,
        sender: User,
        title: String,
        content: String,
        type: NotificationType,
        referenceId: Long
    ) {
        // DB에 알림 저장
        val notification = Notification(
            user = receiver,
            title = title,
            content = content,
            type = type,
            referenceId = referenceId
        )
        notificationRepository.save(notification)
        
        // FCM 알림 전송
        if (receiver.fcmToken != null) {
            val data = mapOf(
                "notificationType" to type.name,
                "conversationId" to referenceId.toString()
            )
            fcmService.sendPushNotification(receiver.fcmToken!!, title, content, data)
            println("${type.name} FCM 알림 전송: ${receiver.getEmail()}")
        }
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
        val currentStatus = conversation.contactExchangeStatus
        if (currentStatus != ContactExchangeStatus.REQUESTED) {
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
                        messenger = request.messenger,
                        message = request.message
                    )
                    contactInfoRepository.save(contactInfo)
                } else {
                    contactInfo.email = request.email ?: contactInfo.email
                    contactInfo.messenger = request.messenger ?: contactInfo.messenger
                    contactInfo.message = request.message ?: contactInfo.message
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

                // FCM 알림 전송
                if (partner.fcmToken != null) {
                    val title = "연락처 교환 승인"
                    val body = "${user.nickname}님이 연락처 교환 요청을 수락했습니다."
                    val data = mapOf(
                        "notificationType" to "CONTACT_EXCHANGE_APPROVED",
                        "conversationId" to conversation.id.toString()
                    )
                    fcmService.sendPushNotification(partner.fcmToken!!, title, body, data)
                    println("연락처 교환 승인 FCM 알림 전송: ${partner.getEmail()}")
                }
            }

            ContactExchangeAction.REJECT -> {
                // 대화의 연락처 교환 상태 업데이트
                conversation.contactExchangeStatus = ContactExchangeStatus.REJECTED
                if (userIsConversationInitiator) {
                    conversation.partnerContactShared = true
                } else {
                    conversation.userContactShared = true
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

                // FCM 알림 전송
                if (partner.fcmToken != null) {
                    val title = "연락처 교환 거절"
                    val body = "${user.nickname}님이 연락처 교환 요청을 거절했습니다."
                    val data = mapOf(
                        "notificationType" to "CONTACT_EXCHANGE_REJECTED",
                        "conversationId" to conversation.id.toString()
                    )
                    fcmService.sendPushNotification(partner.fcmToken!!, title, body, data)
                    println("연락처 교환 거절 FCM 알림 전송: ${partner.getEmail()}")
                }
            }
        }

        return ContactExchangeStatusResponse(
            conversationId = conversation.id,
            requesterId = conversation.requesterId,
            status = conversation.contactExchangeStatus
        )
    }

    @Transactional(readOnly = true)
    fun getContactExchangeInfo(email: String, conversationId: Long): ContactExchangeResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")

        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user
        val partnerContactInfo = contactInfoRepository.findByUserId(partner.id)
        var myContactInfo = contactInfoRepository.findByUserId(user.id)

        return ContactExchangeResponse(
            contactExchangeStatus = conversation.contactExchangeStatus,
            partnerEmail = partnerContactInfo?.email,
            partnerMessenger = partnerContactInfo?.messenger,
            partnerMessage = partnerContactInfo?.message,
            myEmail = myContactInfo?.email,
            myMessenger = myContactInfo?.messenger,
            myMessage = myContactInfo?.message
        )
    }

    @Transactional
    fun blockUser(email: String, request: BlockConversationRequest): BlockResponse {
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
            reasonType = request.blockReason.reasonType,
            reason = request.blockReason.detailReason
        )
        blockedUserRepository.save(blockedUser)

        return BlockResponse(
            conversationId = conversation.id,
            isBlocked = true,
            message = "대화가 차단되었습니다"
        )
    }

    @Transactional
    fun unblockUser(email: String, conversationId: Long): BlockResponse {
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

        return BlockResponse(
            conversationId = conversation.id,
            isBlocked = false,
            message = "차단이 해제되었습니다"
        )
    }

    @Transactional
    fun deleteConversation(email: String, conversationId: Long): BlockResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")

        // 대화를 소프트 딜리트
        conversation.isDeleted = true
        conversationRepository.save(conversation)

        println("대화 소프트 딜리트 완료. 대화 ID: ${conversation.id}")

        // 대화에 포함된 모든 편지도 소프트 딜리트
        val letters = letterRepository.findByConversationIdOrderByCreatedAtAsc(conversation.id)
        letters.forEach { letter ->
            letter.isDeleted = true
            letterRepository.save(letter)
        }

        println("대화에 포함된 ${letters.size}개의 편지 소프트 딜리트 완료")

        if (conversation.partner.id == user.id) {
            notificationService.createNotification(
                userId = conversation.user.id,
                title = "대화 삭제",
                content = "${user.nickname}님이 대화를 떠났습니다.",
                type = NotificationType.CONVERSATION_DELETED,
                referenceId = conversation.id
            )
            if (conversation.user.fcmToken != null) {
                val title = "대화 삭제"
                val body = "${user.nickname}님이 대화를 떠났습니다."
                val data = mapOf(
                    "notificationType" to "CONVERSATION_DELETED",
                    "conversationId" to conversation.id.toString()
                )
                fcmService.sendPushNotification(conversation.user.fcmToken!!, title, body, data)
            }
        }

        if (conversation.user.id == user.id) {
            notificationService.createNotification(
                userId = conversation.partner.id,
                title = "대화 삭제",
                content = "${user.nickname}님이 대화를 떠났습니다.",
                type = NotificationType.CONVERSATION_DELETED,
                referenceId = conversation.id
            )
            if (conversation.partner.fcmToken != null) {
                val title = "대화 삭제"
                val body = "${user.nickname}님이 대화를 떠났습니다."
                val data = mapOf(
                    "notificationType" to "CONVERSATION_DELETED",
                    "conversationId" to conversation.id.toString()
                )
                fcmService.sendPushNotification(conversation.partner.fcmToken!!, title, body, data)
            }
        }

        return BlockResponse(
            conversationId = conversation.id,
            isBlocked = false,
            message = "대화가 삭제되었습니다"
        )
    }

    // 헬퍼 메서드
    private fun getContactExchangeStatusForUser(conversation: Conversation, userId: Long): ContactExchangeStatus {
        // 저장된 status가 REQUESTED 일 때, requesterId와 userId를 비교하여 클라이언트가 해석하도록 유도.
        // 이 메소드 자체는 DB의 상태를 그대로 반환하거나, 혹은 클라이언트에게 더 명확한 상태를 제공하기 위해 
        // DTO 전용 상태(Enum이 아닌 String 등)를 반환할 수도 있으나, 현재는 DB 상태를 반환.
        return if (conversation.contactExchangeStatus == ContactExchangeStatus.REQUESTED) {
            // 만약 클라이언트에서 REQUESTED와 RECEIVED를 구분해야 한다면,
            // 이 함수 대신 DTO에 requesterId를 포함시키고 클라이언트에서 직접 판단하도록 하는 것이
            // Enum에서 RECEIVED를 제거한 현재 상황에 더 적합합니다.
            // 여기서는 일단 DB의 상태를 그대로 반환합니다.
            // 혹은, 이 함수를 호출하는 곳에서 직접 로직을 처리하도록 변경하는 것이 좋습니다.
            conversation.contactExchangeStatus
        } else {
            conversation.contactExchangeStatus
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

    private fun mapConversationToResponse(
        conversation: Conversation,
        user: User
    ): ConversationResponse {
        val partner = if (conversation.user.id == user.id) conversation.partner else conversation.user

        val lastLetter = letterRepository.findFirstByConversationIdOrderByCreatedAtDesc(conversation.id)

        val response = ConversationResponse(
            id = conversation.id,
            userId = conversation.user.id,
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
            requesterId = conversation.requesterId,
            isBlocked = conversation.isBlocked
        )
        return response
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
        println(
            "대화 정보: 사용자=${conversation.user.id}, 상대방=${conversation.partner.id}, " +
                    "생성일=${conversation.createdAt}, 업데이트일=${conversation.updatedAt}"
        )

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
            userId = conversation.user.id,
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
            requesterId = conversation.requesterId,
            isBlocked = conversation.isBlocked
        )
    }

    @Transactional
    fun updateConversation(email: String, conversationId: Long, letterCount: Int) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")

        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")

        // conversation 객체의 속성을 업데이트하고 저장
        conversation.exchangeCount = letterCount

        // 편지 교환 수가 5개에 도달하면 연락처 교환 가능 상태로 변경하고 알림 생성
        if (conversation.exchangeCount >= 5 && conversation.contactExchangeStatus == ContactExchangeStatus.NOT_ELIGIBLE) {
            conversation.contactExchangeStatus = ContactExchangeStatus.ELIGIBLE

            // 양쪽 사용자에게 알림 생성
            val user = conversation.user
            val partner = conversation.partner

            // 사용자 알림 생성
            val userNotification = Notification(
                user = user,
                title = "연락처 교환 가능",
                content = "${partner.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다.",
                type = NotificationType.EXCHANGE_ELIGIBLE,
                referenceId = conversation.id
            )
            notificationRepository.save(userNotification)

            // 상대방 알림 생성
            val partnerNotification = Notification(
                user = partner,
                title = "연락처 교환 가능",
                content = "${user.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다.",
                type = NotificationType.EXCHANGE_ELIGIBLE,
                referenceId = conversation.id
            )
            notificationRepository.save(partnerNotification)

            // FCM 알림 전송 (사용자)
            if (user.fcmToken != null) {
                val title = "연락처 교환 가능"
                val body = "${partner.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다."
                val data = mapOf(
                    "notificationType" to "EXCHANGE_ELIGIBLE",
                    "conversationId" to conversation.id.toString()
                )
                fcmService.sendPushNotification(user.fcmToken!!, title, body, data)
            }

            // FCM 알림 전송 (상대방)
            if (partner.fcmToken != null) {
                val title = "연락처 교환 가능"
                val body = "${user.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다."
                val data = mapOf(
                    "notificationType" to "EXCHANGE_ELIGIBLE",
                    "conversationId" to conversation.id.toString()
                )
                fcmService.sendPushNotification(partner.fcmToken!!, title, body, data)
            }
        }

        conversationRepository.save(conversation) // 저장만 수행, 재할당 없음
    }

    /**
     * 대화를 차단 상태로 표시 (UI 표시용)
     */
    @Transactional
    fun markConversationAsBlocked(email: String, conversationId: Long): BlockResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
            
        // 대화를 차단 상태로 변경
        conversation.isBlocked = true
        conversation.blockedBy = user.id
        conversationRepository.save(conversation)
        
        return BlockResponse(
            conversationId = conversation.id,
            isBlocked = true,
            message = "대화가 차단되었습니다"
        )
    }
    
    /**
     * 대화의 차단 상태 해제 (UI 표시용)
     */
    @Transactional
    fun markConversationAsUnblocked(email: String, conversationId: Long): BlockResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다")
            
        val conversation = conversationRepository.findByIdAndUserId(conversationId, user.id)
            ?: throw NotFoundException("대화를 찾을 수 없습니다")
            
        // 차단된 대화가 아니거나 차단한 사용자가 아닌 경우 예외 처리
        if (!conversation.isBlocked || conversation.blockedBy != user.id) {
            throw ForbiddenException("차단된 대화가 아니거나 차단한 사용자가 아닙니다")
        }
        
        // 대화의 차단 상태 해제
        conversation.isBlocked = false
        conversation.blockedBy = null
        conversationRepository.save(conversation)
        
        return BlockResponse(
            conversationId = conversation.id,
            isBlocked = false,
            message = "차단이 해제되었습니다"
        )
    }
} 