package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.letter.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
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
        @RequestParam(required = false, defaultValue = "latest") sortBy: String
    ): ResponseEntity<List<LetterResponse>> {
        val searchRequest = LetterSearchRequest(
            countryCode = countryCode ?: "ALL",
            gender = gender,
            sortBy = sortBy ?: "latest"
        )
        return ResponseEntity.ok(letterService.getLetters(searchRequest))
    }

    @GetMapping("/{id}")
    fun getLetter(@PathVariable id: Long): ResponseEntity<LetterDetailResponse> {
        return ResponseEntity.ok(letterService.getLetter(id))
    }

    @GetMapping("/my")
    fun getMyLetters(@AuthenticationPrincipal userDetails: UserDetails): ResponseEntity<List<LetterResponse>> {
        return ResponseEntity.ok(letterService.getMyLetters(userDetails.username))
    }

    @PostMapping
    fun createLetter(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: CreateLetterRequest
    ): ResponseEntity<LetterResponse> {
        val createdLetter = letterService.createLetter(userDetails.username, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLetter)
    }

    @PutMapping("/{id}")
    fun updateLetter(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateLetterRequest
    ): ResponseEntity<LetterResponse> {
        return ResponseEntity.ok(letterService.updateLetter(userDetails.username, id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteLetter(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        letterService.deleteLetter(userDetails.username, id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{id}/reply")
    fun replyLetter(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: ReplyLetterRequest
    ): ResponseEntity<ReplyLetterResponse> {
        println("=== 답장 시작: 편지 ID $id ===")
        println("사용자: ${userDetails.username}")
        println("제목: ${request.title}")
        println("내용: ${request.content}")
        
        try {
            val response = letterService.replyLetter(userDetails.username, id, request)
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
} 