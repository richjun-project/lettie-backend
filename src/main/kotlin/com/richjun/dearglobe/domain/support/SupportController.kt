package com.richjun.dearglobe.domain.support

import com.richjun.dearglobe.domain.support.dto.*
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/support")
class SupportController(
    private val supportService: SupportService
) {

    @GetMapping("/notices")
    fun getNotices(): ResponseEntity<NoticeListResponse> {
        return ResponseEntity.ok(supportService.getNotices())
    }

    @GetMapping("/notices/category/{category}")
    fun getNoticesByCategory(@PathVariable category: NoticeCategory): ResponseEntity<NoticeListResponse> {
        return ResponseEntity.ok(supportService.getNoticesByCategory(category))
    }

    @GetMapping("/notices/{noticeId}")
    fun getNoticeById(@PathVariable noticeId: Long): ResponseEntity<NoticeResponse> {
        return ResponseEntity.ok(supportService.getNoticeById(noticeId))
    }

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