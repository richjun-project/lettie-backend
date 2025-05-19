package com.richjun.dearglobe.domain.notice

import com.richjun.dearglobe.domain.notice.dto.*
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NoticeService(
    private val noticeRepository: NoticeRepository
) {
    @Transactional(readOnly = true)
    fun getNotices(): NoticeListResponse {
        val notices = noticeRepository.findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc()
        return NoticeListResponse(
            notices = notices.map { notice ->
                NoticeResponse(
                    id = notice.id,
                    title = notice.title,
                    content = notice.content,
                    category = notice.category,
                    isImportant = notice.isImportant,
                    createdAt = notice.createdAt,
                    updatedAt = notice.updatedAt
                )
            }
        )
    }

    @Transactional(readOnly = true)
    fun getNoticesByCategory(category: NoticeCategory): NoticeListResponse {
        val notices = noticeRepository.findByIsActiveTrueAndCategoryOrderByIsImportantDescCreatedAtDesc(category)
        return NoticeListResponse(
            notices = notices.map { notice ->
                NoticeResponse(
                    id = notice.id,
                    title = notice.title,
                    content = notice.content,
                    category = notice.category,
                    isImportant = notice.isImportant,
                    createdAt = notice.createdAt,
                    updatedAt = notice.updatedAt
                )
            }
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

        val savedNotice = noticeRepository.save(notice)
        return NoticeResponse(
            id = savedNotice.id,
            title = savedNotice.title,
            content = savedNotice.content,
            category = savedNotice.category,
            isImportant = savedNotice.isImportant,
            createdAt = savedNotice.createdAt,
            updatedAt = savedNotice.updatedAt
        )
    }

    @Transactional
    fun updateNotice(id: Long, request: UpdateNoticeRequest): NoticeResponse {
        val notice = noticeRepository.findById(id)
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다: ID $id") }

        notice.title = request.title
        notice.content = request.content
        notice.category = request.category
        notice.isImportant = request.isImportant
        notice.isActive = request.isActive

        val updatedNotice = noticeRepository.save(notice)
        return NoticeResponse(
            id = updatedNotice.id,
            title = updatedNotice.title,
            content = updatedNotice.content,
            category = updatedNotice.category,
            isImportant = updatedNotice.isImportant,
            createdAt = updatedNotice.createdAt,
            updatedAt = updatedNotice.updatedAt
        )
    }

    @Transactional
    fun deleteNotice(id: Long) {
        val notice = noticeRepository.findById(id)
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다: ID $id") }

        notice.isActive = false
        noticeRepository.save(notice)
    }
} 