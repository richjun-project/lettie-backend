package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.letter.dto.*
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.ErrorCode
import com.richjun.dearglobe.global.exception.ForbiddenException
import com.richjun.dearglobe.global.exception.NotFoundException
import lombok.extern.slf4j.Slf4j
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.richjun.dearglobe.domain.user.Gender
import org.springframework.context.ApplicationContext
import jakarta.persistence.EntityManager
import com.richjun.dearglobe.domain.conversation.ConversationRepository

@Service
@Slf4j
class LetterService(
    private val letterRepository: LetterRepository,
    private val userRepository: UserRepository,
    private val applicationContext: ApplicationContext
) {

    @Transactional(readOnly = true)
    fun getLetters(searchRequest: LetterSearchRequest): List<LetterResponse> {
        println("searchRequest: $searchRequest")
        val effectiveCountryCode = searchRequest.countryCode ?: "ALL"
        
        val letters = when {
            searchRequest.gender != null && searchRequest.sortBy == "latest" -> {
                println("sort by latest and gender")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    letterRepository.findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
                        effectiveCountryCode,
                        genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("Invalid gender value: ${searchRequest.gender}")
                    // 유효하지 않은 gender 값이면 gender 없이 조회
                    letterRepository.findLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
                }
            }

            searchRequest.gender != null && searchRequest.sortBy == "country" -> {
                println("sort by country")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    letterRepository.findLettersByCountryAndUserGenderOrderByCountryAsc(
                        effectiveCountryCode,
                        genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("Invalid gender value: ${searchRequest.gender}")
                    // 유효하지 않은 gender 값이면 gender 없이 조회
                    letterRepository.findLettersByCountryOrderByCountryAsc(effectiveCountryCode)
                }
            }

            searchRequest.gender == null && searchRequest.sortBy == "latest" -> {
                println("sort by latest")
                letterRepository.findLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
            }

            else -> {
                println("sort by country")
                letterRepository.findLettersByCountryOrderByCountryAsc(effectiveCountryCode)
            }
        }

        return letters.map { it.toLetterResponse() }
    }

    @Transactional(readOnly = true)
    fun getLetter(id: Long): LetterDetailResponse {
        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        if (!letter.isPublic) {
            throw ForbiddenException("비공개 편지입니다")
        }

        return letter.toLetterDetailResponse()
    }

    @Transactional(readOnly = true)
    fun getMyLetters(email: String): List<LetterResponse> {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        return letterRepository.findByUserId(user.id).map { it.toLetterResponse() }
    }

    @Transactional
    fun createLetter(email: String, request: CreateLetterRequest): LetterResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = Letter(
            title = request.title,
            content = request.content,
            user = user,
            tags = request.tags.toMutableSet(),
            isPublic = request.isPublic
        )

        val savedLetter = letterRepository.save(letter)
        return savedLetter.toLetterResponse()
    }

    @Transactional
    fun updateLetter(email: String, id: Long, request: UpdateLetterRequest): LetterResponse {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        if (letter.user.id != user.id) {
            throw ForbiddenException("해당 편지를 수정할 권한이 없습니다")
        }

        letter.title = request.title
        letter.content = request.content
        letter.tags.clear()
        letter.tags.addAll(request.tags)
        letter.isPublic = request.isPublic

        return letterRepository.save(letter).toLetterResponse()
    }

    @Transactional
    fun deleteLetter(email: String, id: Long) {
        val user = userRepository.findByEmail(email)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)

        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        if (letter.user.id != user.id) {
            throw ForbiddenException("해당 편지를 삭제할 권한이 없습니다")
        }

        letterRepository.delete(letter)
    }

    // Extension functions to convert Letter to DTO
    private fun Letter.toLetterResponse() = LetterResponse(
        id = this.id,
        title = this.title,
        content = this.content,
        from = this.user.nickname,
        countryCode = this.user.countryCode,
        occupation = this.user.occupation ?: "unknown",
        tags = this.tags,
        exchangeCount = this.exchangeCount,
        gender = this.user.gender?.name?.lowercase() ?: "unknown",
        age = this.user.age ?: 0,
        profileImage = this.user.profileImageUrl,
        createdAt = this.createdAt
    )

    private fun Letter.toLetterDetailResponse() = LetterDetailResponse(
        id = this.id,
        title = this.title,
        content = this.content,
        from = this.user.nickname,
        countryCode = this.user.countryCode,
        occupation = this.user.occupation ?: "unknown",
        tags = this.tags,
        exchangeCount = this.exchangeCount,
        gender = this.user.gender?.name?.lowercase() ?: "unknown",
        age = this.user.age ?: 0,
        profileImage = this.user.profileImageUrl,
        createdAt = this.createdAt
    )
    
    @Transactional
    fun replyLetter(email: String, originalLetterId: Long, request: ReplyLetterRequest): ReplyLetterResponse {
        try {
            // 사용자 검증
            val user = userRepository.findByEmail(email)
                ?: throw NotFoundException("사용자를 찾을 수 없습니다", ErrorCode.USER_NOT_FOUND)
            
            // 원본 편지 검증
            val originalLetter = letterRepository.findById(originalLetterId)
                .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $originalLetterId", ErrorCode.LETTER_NOT_FOUND) }
            
            // 본인 편지에는 답장할 수 없음
            if (originalLetter.user.id == user.id) {
                throw ForbiddenException("자신의 편지에는 답장할 수 없습니다")
            }
            
            // 대화(Conversation) 찾기 또는 생성
            val conversationRepository = applicationContext.getBean(ConversationRepository::class.java)
            var conversation = conversationRepository.findByUserIdAndPartnerId(user.id, originalLetter.user.id)
            
            if (conversation == null) {
                // 새로운 대화 생성
                conversation = com.richjun.dearglobe.domain.conversation.Conversation(
                    user = user,
                    partner = originalLetter.user,
                    exchangeCount = 1
                )
                conversationRepository.save(conversation)
            } else {
                // 기존 대화의 교환 횟수 증가
                conversation.exchangeCount++
                conversationRepository.save(conversation)
            }
            
            // 원본 편지의 교환 횟수 증가
            originalLetter.exchangeCount++
            
            // 새 편지 생성 (답장) - conversation 연결
            val replyLetter = Letter(
                title = request.title,
                content = request.content,
                user = user,
                conversation = conversation,  // conversation 연결
                tags = originalLetter.tags,
                isPublic = true
            )
            
            val savedLetter = letterRepository.save(replyLetter)
            
            // 원본 편지에도 conversation 연결 (아직 연결되어 있지 않은 경우)
            if (originalLetter.conversation == null) {
                // Letter 클래스의 conversation 필드가 var가 아니라 val이므로, 
                // 새로운 Letter 객체를 생성하고 저장하는 방식으로 처리해야 합니다.
                // 그러나 현재 코드 구조에서는 직접 필드 수정이 어려울 수 있습니다.
                // 이 부분은 데이터베이스 레벨에서 업데이트해야 할 수 있습니다.
                
                // 예시: JPA나 하이버네이트의 네이티브 쿼리를 사용하여 업데이트
                val entityManager = applicationContext.getBean(EntityManager::class.java)
                entityManager.createNativeQuery(
                    "UPDATE letters SET conversation_id = :conversationId WHERE id = :letterId"
                )
                    .setParameter("conversationId", conversation.id)
                    .setParameter("letterId", originalLetter.id)
                    .executeUpdate()
            }
            
            return ReplyLetterResponse(
                success = true,
                message = "답장이 성공적으로 전송되었습니다",
                letterId = savedLetter.id
            )
        } catch (e: Exception) {
            return ReplyLetterResponse(
                success = false,
                message = e.message,
                letterId = null
            )
        }
    }
} 