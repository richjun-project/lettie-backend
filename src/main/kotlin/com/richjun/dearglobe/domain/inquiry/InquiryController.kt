package com.richjun.dearglobe.domain.inquiry

import com.richjun.dearglobe.domain.inquiry.dto.*
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/inquiries")
class InquiryController(
    private val inquiryService: InquiryService
) {
    @GetMapping
    fun getInquiries(
        @RequestParam(required = false) category: InquiryCategory?,
        @RequestParam(required = false) status: InquiryStatus?,
        pageable: Pageable
    ): ResponseEntity<Page<InquiryResponse>> {
        return ResponseEntity.ok(
            when {
                category != null -> inquiryService.getInquiriesByCategory(category, pageable)
                status != null -> inquiryService.getInquiriesByStatus(status, pageable)
                else -> inquiryService.getInquiries(pageable)
            }
        )
    }

    @GetMapping("/my")
    fun getMyInquiries(
        @AuthenticationPrincipal userDetails: UserDetails,
        pageable: Pageable
    ): ResponseEntity<Page<InquiryResponse>> {
        val userId = userDetails.username.toLong()
        return ResponseEntity.ok(inquiryService.getInquiriesByUser(userId, pageable))
    }

    @PostMapping
    fun createInquiry(
        @AuthenticationPrincipal userDetails: UserDetails,
        @Valid @RequestBody request: CreateInquiryRequest
    ): ResponseEntity<InquiryResponse> {
        val userId = userDetails.username.toLong()
        val createdInquiry = inquiryService.createInquiry(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdInquiry)
    }

    @PutMapping("/{id}")
    fun updateInquiry(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateInquiryRequest
    ): ResponseEntity<InquiryResponse> {
        val userId = userDetails.username.toLong()
        return ResponseEntity.ok(inquiryService.updateInquiry(userId, id, request))
    }

    @PostMapping("/{id}/answer")
    fun answerInquiry(
        @PathVariable id: Long,
        @Valid @RequestBody request: AnswerInquiryRequest
    ): ResponseEntity<InquiryResponse> {
        return ResponseEntity.ok(inquiryService.answerInquiry(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteInquiry(
        @AuthenticationPrincipal userDetails: UserDetails,
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        val userId = userDetails.username.toLong()
        inquiryService.deleteInquiry(userId, id)
        return ResponseEntity.ok().build()
    }
} 