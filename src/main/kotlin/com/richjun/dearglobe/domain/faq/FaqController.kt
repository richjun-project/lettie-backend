package com.richjun.dearglobe.domain.faq

import com.richjun.dearglobe.domain.faq.dto.*
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/support")
class FaqController(
    private val faqService: FaqService
) {

    @GetMapping("/faqs")
    fun getFaqs(): ResponseEntity<FaqListResponse> {
        return ResponseEntity.ok(faqService.getFaqs())
    }

    @GetMapping("/faqs/category/{category}")
    fun getFaqsByCategory(@PathVariable category: FaqCategory): ResponseEntity<FaqCategoryResponse> {
        return ResponseEntity.ok(faqService.getFaqsByCategory(category))
    }


} 