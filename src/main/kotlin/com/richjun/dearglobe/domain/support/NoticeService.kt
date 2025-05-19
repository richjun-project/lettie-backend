package com.richjun.dearglobe.domain.support

import com.richjun.dearglobe.domain.support.dto.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NoticeService(
    private val noticeRepository: NoticeRepository
) {
    fun getNotices(): NoticeListResponse {
        val notices = noticeRepository.findAll()
        return NoticeListResponse(
            notices = notices.map { it.toResponse() }
        )
    }

    fun getNoticesByCategory(category: NoticeCategory): NoticeListResponse {
        val notices = noticeRepository.findByCategory(category)
        return NoticeListResponse(
            notices = notices.map { it.toResponse() }
        )
    }

    @Transactional
    fun createNotice(request: CreateNoticeRequest): NoticeResponse {
        val notice = Notice(
            title = request.title,
            content = request.content,
            category = request.category,
            isImportant = request.isImportant
        )
        return noticeRepository.save(notice).toResponse()
    }

    @Transactional
    fun updateNotice(id: Long, request: UpdateNoticeRequest): NoticeResponse {
        val notice = noticeRepository.findById(id).orElseThrow { IllegalArgumentException("Notice not found") }
        notice.title = request.title
        notice.content = request.content
        notice.category = request.category
        notice.isImportant = request.isImportant
        return notice.toResponse()
    }

    @Transactional
    fun deleteNotice(id: Long) {
        noticeRepository.deleteById(id)
    }
} 