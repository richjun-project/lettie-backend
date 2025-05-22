package com.richjun.dearglobe.domain.notice

import com.richjun.dearglobe.domain.notice.dto.NoticeRequest
import com.richjun.dearglobe.domain.notice.dto.NoticeResponse
import com.richjun.dearglobe.domain.notice.dto.toResponse
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NoticeService(
    private val noticeRepository: NoticeRepository
) {
    /**
     * 모든 활성화된 공지사항 조회 (페이징 적용)
     */
    fun getAllActiveNotices(pageable: Pageable): Page<Notice> {
        print("hello")
        return noticeRepository.findByIsActiveTrueOrderByIsImportantDescCreatedAtDesc(pageable)
    }
    
    /**
     * 카테고리별 공지사항 조회
     */
    fun getNoticesByCategory(category: NoticeCategory, pageable: Pageable): Page<Notice> {
        return noticeRepository.findByCategoryAndIsActiveTrueOrderByIsImportantDescCreatedAtDesc(category, pageable)
    }
    
    /**
     * 중요 공지사항만 조회
     */
    fun getImportantNotices(): List<Notice> {
        return noticeRepository.findByIsImportantTrueAndIsActiveTrueOrderByCreatedAtDesc()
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

    /**
     * 공지사항 생성
     */
    @Transactional
    fun createNotice(request: NoticeRequest): Notice {
        val notice = Notice(
            title = request.title,
            content = request.content,
            category = request.category ?: NoticeCategory.ANNOUNCEMENT,
            isImportant = request.isImportant
        )
        return noticeRepository.save(notice)
    }

    /**
     * 공지사항 수정
     */
    @Transactional
    fun updateNotice(id: Long, request: NoticeRequest): Notice {
        val notice = noticeRepository.findById(id)
            .filter { it.isActive }
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다. (ID: $id)") }
        
        notice.title = request.title
        notice.content = request.content
        request.category?.let { notice.category = it }
        notice.isImportant = request.isImportant
        
        return notice
    }

    /**
     * 공지사항 삭제 (소프트 딜리트)
     */
    @Transactional
    fun deleteNotice(id: Long) {
        val notice = noticeRepository.findById(id)
            .orElseThrow { NotFoundException("공지사항을 찾을 수 없습니다. (ID: $id)") }
        notice.isActive = false
    }
} 