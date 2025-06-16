package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.letter.dto.*
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v2/letters")
class LetterV2Controller(
    private val letterV2Service: LetterV2Service,
    private val letterService: LetterService
) {

    @GetMapping
    fun getLetters(
        @RequestParam(required = false, defaultValue = "ALL") countryCode: String?,
        @RequestParam(required = false) gender: String?,
        @RequestParam(required = false, defaultValue = "newest") sortBy: String,
        @RequestParam(required = false) letterType: String?,
        @AuthenticationPrincipal userDetails: CustomUserDetails?
    ): ResponseEntity<List<LetterV2Response>> {
        println("=== V2 편지 조회 요청 ===")
        println("원본 countryCode 파라미터: '$countryCode'")
        println("letterType 파라미터: '$letterType'")
        
        // letterType 문자열을 enum으로 변환
        val parsedLetterType = letterType?.let { 
            try {
                LetterType.valueOf(it.uppercase())
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        
        val searchRequest = LetterV2SearchRequest(
            countryCode = countryCode ?: "ALL",
            gender = gender,
            sortBy = sortBy ?: "newest",
            userEmail = userDetails?.getEmail(),
            letterType = parsedLetterType
        )
        
        println("LetterV2SearchRequest: $searchRequest")
        return ResponseEntity.ok(letterV2Service.getLetters(searchRequest))
    }

    @GetMapping("/{id}")
    fun getLetter(
        @PathVariable id: Long,
        @AuthenticationPrincipal userDetails: CustomUserDetails?
    ): ResponseEntity<LetterV2DetailResponse> {
        return ResponseEntity.ok(letterV2Service.getLetter(id, userDetails?.getEmail()))
    }

    @GetMapping("/my")
    fun getMyLetters(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<LetterV2Response>> {
        return ResponseEntity.ok(letterV2Service.getMyLetters(userDetails.getEmail()))
    }

    @PostMapping
    fun createLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: CreateLetterV2Request
    ): ResponseEntity<LetterV2Response> {
        val createdLetter = letterV2Service.createLetter(userDetails.getEmail(), request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLetter)
    }

    @PutMapping("/{id}")
    fun updateLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateLetterV2Request
    ): ResponseEntity<LetterV2Response> {
        return ResponseEntity.ok(letterV2Service.updateLetter(userDetails.getEmail(), id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        letterV2Service.deleteLetter(userDetails.getEmail(), id)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/{id}/reply")
    fun replyLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: ReplyLetterV2Request
    ): ResponseEntity<ReplyLetterResponse> {
        println("=== V2 답장 시작: 편지 ID $id ===")
        println("사용자: ${userDetails.getEmail()}")
        println("제목: ${request.title}")
        println("편지 타입: ${request.letterType}")
        println("이미지 URL: ${request.imageUrl}")
        
        try {
            val response = letterV2Service.replyLetter(userDetails.getEmail(), id, request)
            println("=== V2 답장 성공 ===")
            println("응답: $response")
            return ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: Exception) {
            println("=== V2 답장 실패: 에러 발생 ===")
            println("에러 메시지: ${e.message}")
            println("에러 타입: ${e.javaClass.name}")
            e.printStackTrace()
            
            val errorResponse = ReplyLetterResponse(
                success = false,
                message = "서버 오류: ${e.message}",
                letterId = null
            )
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
        }
    }

    @PostMapping("/open")
    fun markLetterAsOpened(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: LetterOpenRequest
    ): ResponseEntity<LetterOpenResponse> {
        // 기존 LetterService의 markLetterAsOpened를 재사용
        // 이 기능은 letterType과 관련이 없으므로 기존 서비스를 사용
        val response = letterService.markLetterAsOpened(userDetails.getEmail(), request.letterId)
        return ResponseEntity.ok(response)
    }
} 