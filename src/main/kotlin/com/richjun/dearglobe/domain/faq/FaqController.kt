package com.richjun.dearglobe.domain.faq

import com.richjun.dearglobe.domain.faq.dto.*
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/support")
class FaqController(
    private val supportService: FaqService
) {

    @GetMapping("/faqs")
    fun getFaqs(): ResponseEntity<FaqListResponse> {
        return ResponseEntity.ok(supportService.getFaqs())
    }

    @GetMapping("/faqs/category/{category}")
    fun getFaqsByCategory(@PathVariable category: FaqCategory): ResponseEntity<FaqCategoryResponse> {
        return ResponseEntity.ok(supportService.getFaqsByCategory(category))
    }

    @PostMapping("/inquiry")
    fun submitInquiry(@Valid @RequestBody request: InquiryRequest): ResponseEntity<InquiryResponse> {
        return ResponseEntity.ok(supportService.submitInquiry(request))
    }

    @GetMapping("/version")
    fun getAppVersion(): ResponseEntity<AppVersionResponse> {
        return ResponseEntity.ok(supportService.getAppVersion())
    }
} 