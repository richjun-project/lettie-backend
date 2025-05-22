package com.richjun.dearglobe.domain.notice

import com.richjun.dearglobe.domain.notice.dto.NoticeListResponse
import com.richjun.dearglobe.domain.notice.dto.NoticeRequest
import com.richjun.dearglobe.domain.notice.dto.NoticeResponse
import com.richjun.dearglobe.domain.notice.dto.toResponse
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/notices")
class NoticeController(
    private val noticeService: NoticeService
) {
    /**
     * 모든 공지사항 조회 (페이징 지원)
     */
    @GetMapping
    fun getAllNotices(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): ResponseEntity<NoticeListResponse> {
        val pageable: Pageable = PageRequest.of(page, size)
        val noticePage = noticeService.getAllActiveNotices(pageable)

        print(noticePage)
        
        val response = NoticeListResponse(
            notices = noticePage.content.map { it.toResponse() },
            totalCount = noticePage.totalElements,
            hasNext = noticePage.hasNext()
        )
        
        return ResponseEntity.ok(response)
    }
    
    /**
     * 카테고리별 공지사항 조회
     */
    @GetMapping("/category/{category}")
    fun getNoticesByCategory(
        @PathVariable category: NoticeCategory,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): ResponseEntity<NoticeListResponse> {
        val pageable: Pageable = PageRequest.of(page, size)
        val noticePage = noticeService.getNoticesByCategory(category, pageable)
        
        val response = NoticeListResponse(
            notices = noticePage.content.map { it.toResponse() },
            totalCount = noticePage.totalElements,
            hasNext = noticePage.hasNext()
        )
        
        return ResponseEntity.ok(response)
    }
    
    /**
     * 중요 공지사항만 조회
     */
    @GetMapping("/important")
    fun getImportantNotices(): ResponseEntity<List<NoticeResponse>> {
        val notices = noticeService.getImportantNotices()
        return ResponseEntity.ok(notices.map { it.toResponse() })
    }

    /**
     * 공지사항 상세 조회
     */
    @GetMapping("/{id}")
    fun getNoticeById(@PathVariable id: Long): ResponseEntity<NoticeResponse> {
        val notice = noticeService.getNoticeById(id)
        return ResponseEntity.ok(notice.toResponse())
    }

    /**
     * 공지사항 생성
     */
    @PostMapping
    fun createNotice(@Valid @RequestBody request: NoticeRequest): ResponseEntity<NoticeResponse> {
        val notice = noticeService.createNotice(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(notice.toResponse())
    }

    /**
     * 공지사항 수정
     */
    @PutMapping("/{id}")
    fun updateNotice(
        @PathVariable id: Long,
        @Valid @RequestBody request: NoticeRequest
    ): ResponseEntity<NoticeResponse> {
        val notice = noticeService.updateNotice(id, request)
        return ResponseEntity.ok(notice.toResponse())
    }

    /**
     * 공지사항 삭제
     */
    @DeleteMapping("/{id}")
    fun deleteNotice(@PathVariable id: Long): ResponseEntity<Unit> {
        noticeService.deleteNotice(id)
        return ResponseEntity.noContent().build()
    }
} 