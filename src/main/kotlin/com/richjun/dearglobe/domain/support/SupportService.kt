package com.richjun.dearglobe.domain.support

import com.richjun.dearglobe.domain.support.dto.*
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SupportService(
    private val noticeRepository: NoticeRepository,
    private val faqRepository: FaqRepository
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

    @Transactional(readOnly = true)
    fun getNoticeById(noticeId: Long): NoticeResponse {
        val notice = noticeRepository.findById(noticeId)
            .orElseThrow { NotFoundException("해당 공지사항을 찾을 수 없습니다") }
        
        if (!notice.isActive) {
            throw NotFoundException("해당 공지사항을 찾을 수 없습니다")
        }
        
        return NoticeResponse(
            id = notice.id,
            title = notice.title,
            content = notice.content,
            category = notice.category,
            isImportant = notice.isImportant,
            createdAt = notice.createdAt,
            updatedAt = notice.updatedAt
        )
    }

    @Transactional(readOnly = true)
    fun getFaqs(): FaqListResponse {
        val faqs = faqRepository.findByIsActiveTrueOrderByCategoryAscDisplayOrderAsc()
        
        // 카테고리별로 그룹화
        val groupedFaqs = faqs.groupBy { it.category }
        
        return FaqListResponse(
            categories = groupedFaqs.map { (category, faqList) ->
                FaqCategoryResponse(
                    category = category,
                    faqs = faqList.map { faq ->
                        FaqResponse(
                            id = faq.id,
                            question = faq.question,
                            answer = faq.answer,
                            category = faq.category
                        )
                    }
                )
            }
        )
    }

    @Transactional(readOnly = true)
    fun getFaqsByCategory(category: FaqCategory): FaqCategoryResponse {
        val faqs = faqRepository.findByIsActiveTrueAndCategoryOrderByDisplayOrderAsc(category)
        
        return FaqCategoryResponse(
            category = category,
            faqs = faqs.map { faq ->
                FaqResponse(
                    id = faq.id,
                    question = faq.question,
                    answer = faq.answer,
                    category = faq.category
                )
            }
        )
    }

    @Transactional
    fun submitInquiry(request: InquiryRequest): InquiryResponse {
        // 실제 구현에서는 이메일 발송 또는 DB에 저장하는 로직 구현
        // 여기서는 간단히 성공 응답만 반환
        return InquiryResponse(
            success = true,
            inquiryId = "INQ-" + System.currentTimeMillis().toString()
        )
    }

    @Transactional(readOnly = true)
    fun getAppVersion(): AppVersionResponse {
        // 실제 구현에서는 DB나 설정에서 버전 정보를 가져오는 로직 구현
        return AppVersionResponse(
            version = "1.0.0",
            buildNumber = "100",
            minRequiredVersion = "1.0.0",
            hasUpdate = false
        )
    }
} 