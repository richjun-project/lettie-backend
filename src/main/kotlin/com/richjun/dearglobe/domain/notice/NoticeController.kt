package com.richjun.dearglobe.domain.notice

import com.richjun.dearglobe.domain.notice.dto.NoticeRequest
import com.richjun.dearglobe.domain.notice.dto.NoticeResponse
import com.richjun.dearglobe.domain.notice.dto.toResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notices")
class NoticeController(
    private val noticeService: NoticeService
) {
    @GetMapping
    fun getAllNotices(): ResponseEntity<List<NoticeResponse>> {
        val notices = noticeService.getAllActiveNotices()
        return ResponseEntity.ok(notices.map { it.toResponse() })
    }

    @PostMapping
    fun createNotice(@Valid @RequestBody request: NoticeRequest): ResponseEntity<NoticeResponse> {
        val notice = noticeService.createNotice(request.title, request.content)
        return ResponseEntity.status(HttpStatus.CREATED).body(notice.toResponse())
    }

    @PutMapping("/{id}")
    fun updateNotice(
        @PathVariable id: Long,
        @Valid @RequestBody request: NoticeRequest
    ): ResponseEntity<NoticeResponse> {
        val notice = noticeService.updateNotice(id, request.title, request.content)
        return ResponseEntity.ok(notice.toResponse())
    }

    @DeleteMapping("/{id}")
    fun deleteNotice(@PathVariable id: Long): ResponseEntity<Unit> {
        noticeService.deleteNotice(id)
        return ResponseEntity.noContent().build()
    }
    
    @GetMapping("/{id}")
    fun getNoticeById(@PathVariable id: Long): ResponseEntity<NoticeResponse> {
        val notice = noticeService.getNoticeById(id)
        return ResponseEntity.ok(notice.toResponse())
    }
} 