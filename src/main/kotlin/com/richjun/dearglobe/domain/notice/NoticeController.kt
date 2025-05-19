package com.richjun.dearglobe.domain.notice

import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notices")
class NoticeController(
    private val noticeService: NoticeService
) {
    @GetMapping
    fun getAllNotices(): List<Notice> {
        return noticeService.getAllActiveNotices()
    }

    @PostMapping
    fun createNotice(@RequestBody request: NoticeRequest): Notice {
        return noticeService.createNotice(request.title, request.content)
    }

    @PutMapping("/{id}")
    fun updateNotice(
        @PathVariable id: Long,
        @RequestBody request: NoticeRequest
    ): Notice {
        return noticeService.updateNotice(id, request.title, request.content)
    }

    @DeleteMapping("/{id}")
    fun deleteNotice(@PathVariable id: Long) {
        noticeService.deleteNotice(id)
    }
}

data class NoticeRequest(
    val title: String,
    val content: String
) 