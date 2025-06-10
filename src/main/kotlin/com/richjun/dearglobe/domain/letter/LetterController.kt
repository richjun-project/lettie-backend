package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.letter.dto.*
import com.richjun.dearglobe.domain.user.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/letters")
class LetterController(
    private val letterService: LetterService
) {

    @GetMapping
    fun getLetters(
        @RequestParam(required = false, defaultValue = "ALL") countryCode: String?,
        @RequestParam(required = false) gender: String?,
        @RequestParam(required = false, defaultValue = "newest") sortBy: String,
        @AuthenticationPrincipal userDetails: CustomUserDetails?
    ): ResponseEntity<List<LetterResponse>> {
        println("=== 편지 조회 요청 ===")
        println("원본 countryCode 파라미터: '$countryCode'")
        
        val searchRequest = LetterSearchRequest(
            countryCode = countryCode ?: "ALL",
            gender = gender,
            sortBy = sortBy ?: "newest",
            userEmail = userDetails?.getEmail()
        )
        
        println("LetterSearchRequest: $searchRequest")
        return ResponseEntity.ok(letterService.getLetters(searchRequest))
    }

    @GetMapping("/{id}")
    fun getLetter(
        @PathVariable id: Long,
        @AuthenticationPrincipal userDetails: CustomUserDetails?
    ): ResponseEntity<LetterDetailResponse> {
        return ResponseEntity.ok(letterService.getLetter(id, userDetails?.getEmail()))
    }

    @GetMapping("/my")
    fun getMyLetters(
        @AuthenticationPrincipal userDetails: CustomUserDetails
    ): ResponseEntity<List<LetterResponse>> {
        return ResponseEntity.ok(letterService.getMyLetters(userDetails.getEmail()))
    }

    @PostMapping
    fun createLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: CreateLetterRequest
    ): ResponseEntity<LetterResponse> {
        val createdLetter = letterService.createLetter(userDetails.getEmail(), request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLetter)
    }

    @PutMapping("/{id}")
    fun updateLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateLetterRequest
    ): ResponseEntity<LetterResponse> {
        return ResponseEntity.ok(letterService.updateLetter(userDetails.getEmail(), id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        letterService.deleteLetter(userDetails.getEmail(), id)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/{id}/reply")
    fun replyLetter(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: ReplyLetterRequest
    ): ResponseEntity<ReplyLetterResponse> {
        println("=== 답장 시작: 편지 ID $id ===")
        println("사용자: ${userDetails.getEmail()}")
        println("제목: ${request.title}")
        println("내용: ${request.content}")
        
        try {
            val response = letterService.replyLetter(userDetails.getEmail(), id, request)
            println("=== 답장 성공 ===")
            println("응답: $response")
            return ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: Exception) {
            println("=== 답장 실패: 에러 발생 ===")
            println("에러 메시지: ${e.message}")
            println("에러 타입: ${e.javaClass.name}")
            e.printStackTrace() // 스택 트레이스 출력
            
            // 클라이언트에게 에러 정보 전달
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
        val response = letterService.markLetterAsOpened(userDetails.getEmail(), request.letterId)
        return ResponseEntity.ok(response)
    }
} 