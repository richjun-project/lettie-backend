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
    private val applicationContext: ApplicationContext,
    private val conversationRepository: ConversationRepository

) {

    @Transactional(readOnly = true)
    fun getLetters(searchRequest: LetterSearchRequest): List<LetterResponse> {
        println("=== 편지 조회 시작 ===")
        println("검색 요청: $searchRequest")
        val effectiveCountryCode = searchRequest.countryCode ?: "ALL"
        println("유효 국가 코드: $effectiveCountryCode")
        
        val letters = when {
            searchRequest.gender != null && searchRequest.sortBy == "latest" -> {
                println("최신순 + 성별 필터 조회")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    println("성별: $genderEnum")
                    letterRepository.findLettersByCountryAndUserGenderOrderByCreatedAtDesc(
                        effectiveCountryCode,
                        genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("유효하지 않은 gender 값: ${searchRequest.gender}")
                    // 유효하지 않은 gender 값이면 gender 없이 조회
                    letterRepository.findLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
                }
            }

            searchRequest.gender != null && searchRequest.sortBy == "country" -> {
                println("국가순 + 성별 필터 조회")
                try {
                    val genderEnum = Gender.valueOf(searchRequest.gender)
                    println("성별: $genderEnum")
                    letterRepository.findLettersByCountryAndUserGenderOrderByCountryAsc(
                        effectiveCountryCode,
                        genderEnum
                    )
                } catch (e: IllegalArgumentException) {
                    println("유효하지 않은 gender 값: ${searchRequest.gender}")
                    // 유효하지 않은 gender 값이면 gender 없이 조회
                    letterRepository.findLettersByCountryOrderByCountryAsc(effectiveCountryCode)
                }
            }

            searchRequest.gender == null && searchRequest.sortBy == "latest" -> {
                println("최신순 조회 (성별 필터 없음)")
                letterRepository.findLettersByCountryOrderByCreatedAtDesc(effectiveCountryCode)
            }

            else -> {
                println("국가순 조회 (성별 필터 없음)")
                letterRepository.findLettersByCountryOrderByCountryAsc(effectiveCountryCode)
            }
        }
        
        println("조회된 편지 수: ${letters.size}")
        val result = letters.map { it.toLetterResponse() }
        println("=== 편지 조회 완료 ===")
        return result
    }

    @Transactional(readOnly = true)
    fun getLetter(id: Long): LetterDetailResponse {
        val letter = letterRepository.findById(id)
            .orElseThrow { NotFoundException("편지를 찾을 수 없습니다: ID $id", ErrorCode.LETTER_NOT_FOUND) }

        // 비공개 편지 중 답장이 아닌 경우에만 접근 제한
        if (!letter.isPublic && !letter.isReply) {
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
        var conversation = conversationRepository.findByUserIdAndPartnerId(user.id, originalLetter.user.id)
        
        println("=== 대화 관련 정보 ===")
        println("사용자 ID: ${user.id}")
        println("원본 편지 작성자 ID: ${originalLetter.user.id}")
        println("기존 대화 존재 여부: ${conversation != null}")

        if (conversation == null) {
            // 새로운 대화 생성
            println("새로운 대화 생성 중...")
            conversation = com.richjun.dearglobe.domain.conversation.Conversation(
                user = user,
                partner = originalLetter.user,
                exchangeCount = 1
            )
            conversation = conversationRepository.save(conversation)
            println("새로운 대화 생성 완료. 대화 ID: ${conversation.id}")
        } else {
            // 기존 대화의 교환 횟수 증가
            println("기존 대화 업데이트 중. 대화 ID: ${conversation.id}")
            conversation.exchangeCount++
            conversation = conversationRepository.save(conversation)
            println("대화 exchangeCount 업데이트 완료: ${conversation.exchangeCount}")
        }
        
        // 원본 편지의 교환 횟수 증가
        originalLetter.exchangeCount++
        
        // 새 편지 생성 (답장) - conversation 연결
        val replyLetter = Letter(
            title = request.title,
            content = request.content,
            user = user,
            conversation = conversation,  // conversation 연결
            tags = mutableSetOf(),  // 빈 태그 세트 사용
            isPublic = false,  // 오늘의 편지에 표시되지 않도록 false로 설정
            isReply = true  // 답장 편지임을 표시
        )
        
        val savedLetter = letterRepository.save(replyLetter)
        
        // 원본 편지에도 conversation 연결 (아직 연결되어 있지 않은 경우)
        if (originalLetter.conversation == null) {
            try {
                println("=== 원본 편지에 Conversation 연결 시작 ===")
                println("원본 편지 ID: ${originalLetter.id}")
                println("Conversation ID: ${conversation.id}")
                
                // EntityManager를 통한 직접 업데이트
                val entityManager = applicationContext.getBean(EntityManager::class.java)
                val updateCount = entityManager.createNativeQuery(
                    "UPDATE letters SET conversation_id = :conversationId WHERE id = :letterId"
                )
                    .setParameter("conversationId", conversation.id)
                    .setParameter("letterId", originalLetter.id)
                    .executeUpdate()
                    
                println("업데이트된 레코드 수: $updateCount")
                
                // 업데이트 후 변경 사항 확인
                val updatedLetter = letterRepository.findById(originalLetter.id).orElse(null)
                println("업데이트 후 원본 편지의 Conversation ID: ${updatedLetter?.conversation?.id ?: "null"}")
                
                if (updateCount == 0 || updatedLetter?.conversation == null) {
                    println("=== 원본 편지 업데이트 실패, 새 방법 시도 중 ===")
                    
                    // 다른 방법: 엔티티를 직접 업데이트하는 쿼리 실행
                    entityManager.flush()
                    entityManager.clear()
                    
                    // 대화가 연결되지 않은 경우를 명시적으로 처리
                    entityManager.createNativeQuery(
                        "UPDATE letters SET conversation_id = :conversationId WHERE id = :letterId AND conversation_id IS NULL"
                    )
                        .setParameter("conversationId", conversation.id)
                        .setParameter("letterId", originalLetter.id)
                        .executeUpdate()
                }
                
                println("=== 원본 편지에 Conversation 연결 완료 ===")
            } catch (e: Exception) {
                println("=== 원본 편지에 Conversation 연결 실패 ===")
                println("에러 메시지: ${e.message}")
                e.printStackTrace()
                // 실패해도 계속 진행 (답장 자체는 성공)
            }
        }
        
        return ReplyLetterResponse(
            success = true,
            message = "답장이 성공적으로 전송되었습니다",
            letterId = savedLetter.id
        )
    }
} 