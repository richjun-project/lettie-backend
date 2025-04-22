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
        val response = letterService.replyLetter(userDetails.username, id, request)
        return if (response.success) {
            ResponseEntity.status(HttpStatus.CREATED).body(response)
        } else {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response)
        }
    }
} 