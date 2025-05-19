package com.richjun.dearglobe.domain.support

import com.richjun.dearglobe.domain.support.dto.*
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/notices")
class NoticeController(
    private val noticeService: NoticeService
) {
    @GetMapping
    fun getNotices(
        @RequestParam(required = false) category: NoticeCategory?
    ): ResponseEntity<NoticeListResponse> {
        return ResponseEntity.ok(
            if (category != null) {
                noticeService.getNoticesByCategory(category)
            } else {
                noticeService.getNotices()
            }
        )
    }

    @PostMapping
    fun createNotice(
        @Valid @RequestBody request: CreateNoticeRequest
    ): ResponseEntity<NoticeResponse> {
        val createdNotice = noticeService.createNotice(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNotice)
    }

    @PutMapping("/{id}")
    fun updateNotice(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateNoticeRequest
    ): ResponseEntity<NoticeResponse> {
        return ResponseEntity.ok(noticeService.updateNotice(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteNotice(
        @PathVariable id: Long
    ): ResponseEntity<Void> {
        noticeService.deleteNotice(id)
        return ResponseEntity.ok().build()
    }
} 