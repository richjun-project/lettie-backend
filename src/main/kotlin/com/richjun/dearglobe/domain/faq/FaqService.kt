package com.richjun.dearglobe.domain.faq

import com.richjun.dearglobe.domain.faq.dto.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FaqService(
    private val faqRepository: FaqRepository
) {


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


} 