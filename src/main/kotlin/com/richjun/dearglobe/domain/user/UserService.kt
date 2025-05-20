package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.conversation.ConversationRepository
import com.richjun.dearglobe.domain.conversation.ConversationService
import com.richjun.dearglobe.domain.gem.GemService
import com.richjun.dearglobe.domain.letter.LetterRepository
import com.richjun.dearglobe.domain.letter.LetterService
import com.richjun.dearglobe.domain.user.dto.*
import com.richjun.dearglobe.global.exception.UserNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val gemService: GemService,
    private val conversationService: ConversationService,
    private val conversationRepository: ConversationRepository,
    private val letterService: LetterService,
    private val letterRepository: LetterRepository
) {
    private val logger = LoggerFactory.getLogger(UserService::class.java)

    @Transactional
    fun createProfile(email: String, request: ProfileCreateRequest): ProfileCreateResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        user.createProfile(
            request.gender?.let { Gender.valueOf(it.uppercase()) },
            request.age,
            request.bio,
            request.occupation,
            request.profileImageUrl,
            request.interests,
            request.characters
        )

        user.updateIsProfileCreated(true)
        userRepository.save(user)


        return ProfileCreateResponse(
            user.gender,
            user.age,
            user.bio,
            user.occupation,
            user.profileImageUrl,
            user.interests,
            user.characters
        )
    }

    fun getProfileCreateStatus(email: String): ProfileCreateStatusResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        return ProfileCreateStatusResponse(user.isProfileCreated)
    }

    @Transactional
    fun updateProfile(email: String, request: ProfileUpdateRequest): ProfileResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        user.updateProfile(
            nickname = request.nickname,
            gender = request.gender?.let { Gender.valueOf(it.uppercase()) },
            age = request.age,
            bio = request.bio,
            profileImageUrl = request.profileImageUrl,
            occupation = request.occupation,
            interests = request.interests.toSet(),
            characters = request.characters.toSet()
        )

        userRepository.save(user)



        return ProfileResponse(
            id = user.id,
            email = user.getEmail(),
            nickname = user.nickname,
            gender = user.gender?.name?.lowercase(),
            age = user.age,
            bio = user.bio,
            occupation = user.occupation,
            interests = user.interests.toList(),
            characters = user.characters.toList(),
            profileImageUrl = user.profileImageUrl,
        )
    }

    @Transactional(readOnly = true)
    fun getProfile(email: String): ProfileResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 젬 카운트는 실제 서비스에서는 GemService에서 가져와야 함
        // 여기서는 임시로 0 설정
        val gemCount = gemService.getGemBalance(email).gems

        return ProfileResponse(
            id = user.id,
            email = user.getEmail(),
            nickname = user.nickname,
            gender = user.gender?.name?.lowercase(),
            age = user.age,
            bio = user.bio,
            occupation = user.occupation,
            interests = user.interests.toList(),
            characters = user.characters.toList(),
            profileImageUrl = user.profileImageUrl,
        )
    }

    @Transactional(readOnly = true)
    fun getAvailableInterests(): InterestResponse {
        // 실제 구현에서는 DB나 설정에서 가져오는 로직 구현
        val interests = listOf("영화", "여행", "음악", "요리", "독서", "스포츠", "게임", "미술", "댄스", "사진")
        return InterestResponse(interests)
    }

    @Transactional(readOnly = true)
    fun getNotificationSettings(email: String): NotificationSettingsResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        return NotificationSettingsResponse(
            newLetterNotification = user.isNotificationEnabled,
            contactExchangeNotification = user.isNotificationEnabled,
            systemNotification = user.isNotificationEnabled
        )
    }

    @Transactional
    fun updateNotificationSettings(
        email: String,
        request: NotificationSettingsUpdateRequest
    ): NotificationSettingsResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 모든 알림 설정이 동일한 값을 가지도록 함
        val isEnabled =
            request.newLetterNotification && request.contactExchangeNotification && request.systemNotification
        user.isNotificationEnabled = isEnabled
        userRepository.save(user)

        return NotificationSettingsResponse(
            newLetterNotification = isEnabled,
            contactExchangeNotification = isEnabled,
            systemNotification = isEnabled
        )
    }

    @Transactional(readOnly = true)
    fun getLanguageSettings(email: String): LanguageSettingsResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 실제 구현에서는 사용자의 언어 설정을 가져오는 로직 구현
        // 여기서는 기본값 반환
        return LanguageSettingsResponse(
            language = "ko"
        )
    }

    @Transactional
    fun updateLanguageSettings(email: String, request: LanguageSettingsUpdateRequest): LanguageSettingsResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 실제 구현에서는 사용자의 언어 설정을 업데이트하는 로직 구현
        // 여기서는 입력 값을 그대로 반환
        return LanguageSettingsResponse(
            language = request.language
        )
    }

    @Transactional
    fun logout(email: String) {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 실제 구현에서는 로그아웃 처리 로직 구현
        // 예: refreshToken 무효화, 세션 종료 등
    }

    @Transactional
    fun updateFcmToken(email: String, fcmToken: String) {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        user.updateFcmToken(fcmToken)
        userRepository.save(user)

        logger.info("사용자 FCM 토큰 업데이트 완료: $email")
    }

    @Transactional
    fun deleteAccount(email: String): DeleteAccountResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        // 사용자 계정 소프트 딜리트
        user.isDeleted = true
        userRepository.save(user)

        val allConversations = conversationRepository.findByUserIdOrderByUpdatedAtDesc(user.id)
        val allLetters = letterRepository.findByUserId(user.id)

        allConversations.forEach() { conversation ->
            conversation.isDeleted = true
            conversationRepository.save(conversation)
        }

        allLetters.forEach() { letter ->
            letter.isDeleted = true
            letterRepository.save(letter)
        }

        // 관련 데이터 처리
        // 1. FCM 토큰 삭제
        user.updateFcmToken(null)

        // 2. 리프레시 토큰 삭제
        user.updateRefreshToken(null)

        return DeleteAccountResponse(
            success = true,
            message = "회원 탈퇴가 완료되었습니다"
        )
    }
} 