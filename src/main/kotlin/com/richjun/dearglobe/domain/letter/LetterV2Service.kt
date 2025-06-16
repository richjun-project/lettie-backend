package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.conversation.Conversation
import com.richjun.dearglobe.domain.conversation.ConversationRepository
import com.richjun.dearglobe.domain.conversation.ContactExchangeStatus
import com.richjun.dearglobe.domain.letter.dto.*
import com.richjun.dearglobe.domain.notification.Notification
import com.richjun.dearglobe.domain.notification.NotificationRepository
import com.richjun.dearglobe.domain.notification.NotificationType
import com.richjun.dearglobe.domain.report.ReportService
import com.richjun.dearglobe.domain.user.*
import com.richjun.dearglobe.domain.user.block.BlockedUserService
import com.richjun.dearglobe.global.exception.ErrorCode
import com.richjun.dearglobe.global.exception.ForbiddenException
import com.richjun.dearglobe.global.exception.NotFoundException
import com.richjun.dearglobe.global.exception.LetterAlreadyRepliedException
import com.richjun.dearglobe.global.exception.LetterSelfReplyNotAllowedException
import com.richjun.dearglobe.global.exception.LetterPrivateAccessDeniedException
import com.richjun.dearglobe.global.exception.LetterConcurrentReplyException
import com.richjun.dearglobe.global.firebase.FCMService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LetterV2Service(
    private val letterRepository: LetterRepository,
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val blockedUserService: BlockedUserService,
    private val reportService: ReportService,
    private val fcmService: FCMService,
    private val notificationRepository: NotificationRepository,
    private val letterOpenRecordRepository: LetterOpenRecordRepository
) {

    @Transactional(readOnly = true)
    fun getLetters(searchRequest: LetterV2SearchRequest): List<LetterV2Response> {
        println("=== V2 편지 조회 시작 ===")
        println("검색 요청: $searchRequest")
        val effectiveCountryCode = searchRequest.countryCode ?: "ALL"
        println("유효 국가 코드: $effectiveCountryCode")

        val letters = when {
            searchRequest.gender != null && searchRequest.sortBy == "newest" -> {
                println("최신순 + 성별 필터 조회 (답장 가능한 편지만)")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    println("성별: $genderEnum")
                    letterRepository.findAvailableLettersByCountryAndUserGenderOrderByCreatedAtDesc(
                        effectiveCountryCode, genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("유효하지 않은 gender 값: ${searchRequest.gender}")
                    letterRepository.findAvailableLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
                }
            }

            searchRequest.gender != null && searchRequest.sortBy == "oldest" -> {
                println("오래된순 + 성별 필터 조회 (답장 가능한 편지만)")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    println("성별: $genderEnum")
                    letterRepository.findAvailableLettersByCountryAndUserGenderOrderByCreatedAtAsc(
                        effectiveCountryCode, genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("유효하지 않은 gender 값: ${searchRequest.gender}")
                    letterRepository.findAvailableLettersByCountryOrderByCreatedAtAsc(effectiveCountryCode)
                }
            }

            searchRequest.gender == null && searchRequest.sortBy == "newest" -> {
                println("최신순 조회 (답장 가능한 편지만, 성별 필터 없음)")
                letterRepository.findAvailableLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
            }

            else -> {
                println("오래된순 조회 (답장 가능한 편지만, 성별 필터 없음)")
                letterRepository.findAvailableLettersByCountryOrderByCreatedAtAsc(effectiveCountryCode)
            }
        }

        println("조회된 편지 수: ${letters.size}")

        // letterType 필터링 적용
        val letterTypeFilteredLetters = if (searchRequest.letterType != null) {
            println("V2 편지 타입 필터링 적용: ${searchRequest.letterType}")
            letters.filter { letter ->
                letter.letterType == searchRequest.letterType
            }
        } else {
            letters
        }
        println("V2 편지 타입 필터링 후 편지 수: ${letterTypeFilteredLetters.size}")

        // 사용자 이메일이 제공된 경우 사용자 정보 확인
        val result = if (searchRequest.userEmail != null) {
            val user = userRepository.findByEmail(searchRequest.userEmail)
            if (user != null) {
                // 차단한 사용자 ID 목록 가져오기
                val blockedUserIds = blockedUserService.getBlockedUserIds(user.id)
                // 신고한 사용자 ID 목록 가져오기
                val reportedUserIds = reportService.getReportedUserIds(user.id)
                // 차단 또는 신고한 사용자 ID 목록 (중복 제거)
                val excludedUserIds = (blockedUserIds + reportedUserIds).toSet()
                println("차단/신고 제외할 사용자 ID 수: ${excludedUserIds.size}")

                // 차단/신고한 사용자가 작성한 편지는 제외
                val filteredLetters = letterTypeFilteredLetters.filter { letter ->
                    !excludedUserIds.contains(letter.user.id)
                }
                println("필터링 후 편지 수: ${filteredLetters.size}")

                // 사용자가 참여한 모든 대화 목록을 찾음
                val userConversations = conversationRepository.findByUserIdOrPartnerId(user.id, user.id)
                val userConversationIds = userConversations.map { it.id }.toSet()

                // 각 편지에 대해 처리
                filteredLetters.map { letter ->
                    val isMyLetter = letter.user.id == user.id
                    val isAlreadyOpened = if (isMyLetter) {
                        false
                    } else {
                        (letter.conversation?.id in userConversationIds) || letterOpenRecordRepository.existsByUserIdAndLetterId(
                            user.id,
                            letter.id
                        )
                    }
                    letter.toLetterV2ResponseWithStatus(isAlreadyOpened, isMyLetter)
                }
            } else {
                letterTypeFilteredLetters.map { it.toLetterV2Response() }
            }
        } else {
            letterTypeFilteredLetters.map { it.toLetterV2Response() }
        }

        println("=== V2 편지 조회 완료 ===")
        return result
    }

    @Transactional(readOnly = true)
    fun getLetter(id: Long, email: String? = null): LetterV2DetailResponse {
        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        // 비공개 편지 중 답장이 아닌 경우에만 접근 제한
        if (!letter.isPublic && !letter.isReply) {
            throw LetterPrivateAccessDeniedException()
        }

        // 이미 답장이 있는 편지인지 확인 (conversation이 있으면 답장이 있는 것)
        if (letter.conversation != null) {
            throw LetterAlreadyRepliedException()
        }

        // 사용자가 로그인한 경우 추가 검증
        if (email != null) {
            val user = userRepository.findByEmail(email)
            if (user != null) {
                // 자신의 편지에는 답장할 수 없음
                if (letter.user.id == user.id) {
                    throw LetterSelfReplyNotAllowedException()
                }
            }
        }

        return letter.toLetterV2DetailResponse()
    }

    @Transactional(readOnly = true)
    fun getMyLetters(email: String): List<LetterV2Response> {
        val user =
            userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        return letterRepository.findByUserId(user.id).map { it.toLetterV2Response() }
    }

    @Transactional
    fun createLetter(email: String, request: CreateLetterV2Request): LetterV2Response {
        val user =
            userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = Letter(
            title = request.title,
            content = request.content,
            letterType = request.letterType,
            imageUrl = request.imageUrl,
            user = user,
            tags = request.tags.toMutableSet(),
            isPublic = request.isPublic
        )

        val savedLetter = letterRepository.save(letter)
        return savedLetter.toLetterV2Response()
    }

    @Transactional
    fun updateLetter(email: String, id: Long, request: UpdateLetterV2Request): LetterV2Response {
        val user =
            userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        if (letter.user.id != user.id) {
            throw ForbiddenException("해당 편지를 수정할 권한이 없습니다")
        }

        letter.title = request.title
        letter.content = request.content
        letter.letterType = request.letterType
        letter.imageUrl = request.imageUrl
        letter.tags.clear()
        letter.tags.addAll(request.tags)
        letter.isPublic = request.isPublic

        return letterRepository.save(letter).toLetterV2Response()
    }

    @Transactional
    fun deleteLetter(email: String, id: Long) {
        val user =
            userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        if (letter.user.id != user.id) {
            throw ForbiddenException("해당 편지를 삭제할 권한이 없습니다")
        }

        // 실제로 삭제하지 않고 isDeleted 플래그를 true로 설정
        letter.isDeleted = true
        letterRepository.save(letter)

        println("V2 편지 소프트 딜리트 완료. 편지 ID: ${letter.id}")
    }

    @Transactional
    fun replyLetter(email: String, originalLetterId: Long, request: ReplyLetterV2Request): ReplyLetterResponse {
        println("=== V2 답장 처리 시작 ===")
        println("사용자 이메일: $email")
        println("원본 편지 ID: $originalLetterId")
        println("제목: ${request.title}")

        // 사용자 검증
        val user =
            userRepository.findByEmail(email) ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        // 원본 편지 검증 (낙관적 락을 위해 다시 조회)
        var originalLetter = letterRepository.findById(originalLetterId)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $originalLetterId", ErrorCode.LETTER_NOT_FOUND) }

        if (originalLetter.isDeleted) {
            throw NotFoundException("이미 삭제된 편지입니다", ErrorCode.LETTER_NOT_FOUND)
        }

        println("=== 대화 생성 및 원본 편지 연결 ===")
        println("사용자 ID: ${user.id}")
        println("원본 편지 작성자 ID: ${originalLetter.user.id}")

        val savedConversation: Conversation

        if(originalLetter.conversation == null){
            // 새로운 대화 생성
            val conversation = Conversation(
                user = user,
                partner = originalLetter.user,
                exchangeCount = 0
            )
            savedConversation = conversationRepository.save(conversation)
            println("새로운 대화 생성 완료. 대화 ID: ${savedConversation.id}")

            try {
                // 원본 편지에 conversation 연결 (낙관적 락 사용)
                originalLetter.conversation = savedConversation
                originalLetter = letterRepository.save(originalLetter)
                println("원본 편지에 conversation 연결 완료")
            } catch (e: Exception) {
                // 동시성 문제로 실패한 경우 (다른 사용자가 이미 답장을 시작함)
                println("동시성 문제 발생: ${e.message}")
                throw LetterConcurrentReplyException()
            }
        } else {
            savedConversation = originalLetter.conversation!!
        }

        // 새 편지 생성 (답장) - conversation 연결
        val replyLetter = Letter(
            title = request.title,
            content = request.content,
            letterType = request.letterType,
            imageUrl = request.imageUrl,
            user = user,
            conversation = savedConversation,
            tags = mutableSetOf(),
            isPublic = false,
            isReply = true
        )

        val savedLetter = letterRepository.save(replyLetter)
        println("V2 답장 편지 저장 완료. 편지 ID: ${savedLetter.id}")

        // 원본 편지 작성자에게 알림 보내기
        val recipient = originalLetter.user
        val notification = Notification(
            user = recipient,
            title = "새 답장이 도착했습니다",
            content = "${user.nickname}님이 당신의 편지에 답장을 보냈습니다.",
            type = NotificationType.NEW_LETTER,
            referenceId = savedConversation.id
        )
        notificationRepository.save(notification)

        // FCM 알림 전송
        if (recipient.fcmToken != null && recipient.isNotificationEnabled) {
            val title = "새 답장이 도착했습니다"
            val body = "${user.nickname}님이 당신의 편지에 답장을 보냈습니다."
            val data = mapOf(
                "letterType" to "reply",
                "conversationId" to savedConversation.id.toString(),
                "senderId" to user.id.toString()
            )
            fcmService.sendPushNotification(recipient.fcmToken!!, title, body, data)
            println("FCM 알림 전송: ${recipient.getEmail()}")
        }

        // 전체 편지 개수를 조회하여 conversation의 exchangeCount 업데이트
        val letterCount = letterRepository.countByConversationId(savedConversation.id)
        println("대화(ID: ${savedConversation.id})의 전체 편지 개수: $letterCount")

        savedConversation.exchangeCount = letterCount

        // 편지 교환 수가 5개에 도달하면 연락처 교환 가능 상태로 변경하고 알림 생성
        if (savedConversation.exchangeCount >= 5 && savedConversation.contactExchangeStatus == ContactExchangeStatus.NOT_ELIGIBLE) {
            savedConversation.contactExchangeStatus = ContactExchangeStatus.ELIGIBLE

            // 양쪽 사용자에게 알림 생성
            val userNotification = Notification(
                user = savedConversation.user,
                title = "연락처 교환 가능",
                content = "${savedConversation.partner.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다.",
                type = NotificationType.EXCHANGE_ELIGIBLE,
                referenceId = savedConversation.id
            )
            notificationRepository.save(userNotification)

            val partnerNotification = Notification(
                user = savedConversation.partner,
                title = "연락처 교환 가능",
                content = "${savedConversation.user.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다.",
                type = NotificationType.EXCHANGE_ELIGIBLE,
                referenceId = savedConversation.id
            )
            notificationRepository.save(partnerNotification)

            // FCM 알림 전송 (사용자)
            if (savedConversation.user.fcmToken != null && savedConversation.user.isNotificationEnabled) {
                val title = "연락처 교환 가능"
                val body = "${savedConversation.partner.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다."
                val data = mapOf(
                    "notificationType" to "EXCHANGE_ELIGIBLE", "conversationId" to savedConversation.id.toString()
                )
                fcmService.sendPushNotification(savedConversation.user.fcmToken!!, title, body, data)
            }

            // FCM 알림 전송 (상대방)
            if (savedConversation.partner.fcmToken != null && savedConversation.partner.isNotificationEnabled) {
                val title = "연락처 교환 가능"
                val body = "${savedConversation.user.nickname}님과의 대화에서 연락처 교환이 가능해졌습니다."
                val data = mapOf(
                    "notificationType" to "EXCHANGE_ELIGIBLE", "conversationId" to savedConversation.id.toString()
                )
                fcmService.sendPushNotification(savedConversation.partner.fcmToken!!, title, body, data)
            }
        }

        conversationRepository.save(savedConversation)
        println("V2 대화 exchangeCount를 ${letterCount}로 업데이트 완료")

        return ReplyLetterResponse(
            success = true, message = "답장이 성공적으로 전송되었습니다", letterId = savedLetter.id
        )
    }

    // Extension functions to convert Letter to V2 DTO
    private fun Letter.toLetterV2Response() = LetterV2Response(
        id = this.id,
        userId = this.user.id,
        title = this.title,
        content = this.content,
        letterType = this.letterType,
        imageUrl = this.imageUrl,
        from = this.user.nickname,
        countryCode = this.user.countryCode,
        occupation = this.user.occupation ?: "unknown",
        tags = this.tags,
        exchangeCount = this.exchangeCount,
        gender = this.user.gender?.name?.lowercase() ?: "unknown",
        age = this.user.age ?: 0,
        profileImage = this.user.profileImageUrl,
        createdAt = this.createdAt,
        isAlreadyOpened = false,
        isMyLetter = false,
        conversationId = this.conversation?.id
    )

    private fun Letter.toLetterV2ResponseWithStatus(isAlreadyOpened: Boolean, isMyLetter: Boolean) = LetterV2Response(
        id = this.id,
        userId = this.user.id,
        title = this.title,
        content = this.content,
        letterType = this.letterType,
        imageUrl = this.imageUrl,
        from = this.user.nickname,
        countryCode = this.user.countryCode,
        occupation = this.user.occupation ?: "unknown",
        tags = this.tags,
        exchangeCount = this.exchangeCount,
        gender = this.user.gender?.name?.lowercase() ?: "unknown",
        age = this.user.age ?: 0,
        profileImage = this.user.profileImageUrl,
        createdAt = this.createdAt,
        isAlreadyOpened = isAlreadyOpened,
        isMyLetter = isMyLetter,
        conversationId = this.conversation?.id
    )

    private fun Letter.toLetterV2DetailResponse() = LetterV2DetailResponse(
        id = this.id,
        userId = this.user.id,
        title = this.title,
        content = this.content,
        letterType = this.letterType,
        imageUrl = this.imageUrl,
        from = this.user.nickname,
        countryCode = this.user.countryCode,
        occupation = this.user.occupation ?: "unknown",
        tags = this.tags,
        exchangeCount = this.exchangeCount,
        gender = this.user.gender?.name?.lowercase() ?: "unknown",
        age = this.user.age ?: 0,
        profileImage = this.user.profileImageUrl,
        createdAt = this.createdAt,
        conversationId = this.conversation?.id
    )
} 