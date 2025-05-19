package com.richjun.dearglobe.domain.notice

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NoticeService(
    private val noticeRepository: NoticeRepository
) {
    fun getAllActiveNotices(): List<Notice> {
        return noticeRepository.findByIsActiveTrue()
    }

    @Transactional
    fun createNotice(title: String, content: String): Notice {
        val notice = Notice(title = title, content = content)
        return noticeRepository.save(notice)
    }

    @Transactional
    fun updateNotice(id: Long, title: String, content: String): Notice {
        val notice = noticeRepository.findById(id).orElseThrow { NoSuchElementException("Notice not found") }
        notice.title = title
        notice.content = content
        return notice
    }

    @Transactional
    fun deleteNotice(id: Long) {
        val notice = noticeRepository.findById(id).orElseThrow { NoSuchElementException("Notice not found") }
        notice.isActive = false
    }
} 