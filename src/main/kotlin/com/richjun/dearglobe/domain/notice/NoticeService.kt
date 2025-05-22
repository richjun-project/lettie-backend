package com.richjun.dearglobe.domain.notice

import com.richjun.dearglobe.global.exception.NotFoundException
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
    
    /**
     * 공지사항 ID로 상세 정보 조회
     *
     * @param id 공지사항 ID
     * @return 공지사항 정보
     * @throws NotFoundException 공지사항을 찾을 수 없는 경우
     */
    fun getNoticeById(id: Long): Notice {
        return noticeRepository.findById(id)
            .filter { it.isActive } // 활성화된 공지사항만 조회
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다. (ID: $id)") }
    }

    @Transactional
    fun createNotice(title: String, content: String): Notice {
        val notice = Notice(title = title, content = content)
        return noticeRepository.save(notice)
    }

    @Transactional
    fun updateNotice(id: Long, title: String, content: String): Notice {
        val notice = noticeRepository.findById(id)
            .filter { it.isActive }
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다. (ID: $id)") }
        notice.title = title
        notice.content = content
        return notice
    }

    @Transactional
    fun deleteNotice(id: Long) {
        val notice = noticeRepository.findById(id)
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다. (ID: $id)") }
        notice.isActive = false
    }
} 