package com.richjun.dearglobe.domain.inquiry

import com.richjun.dearglobe.domain.inquiry.dto.*
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.global.exception.NotFoundException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InquiryService(
    private val inquiryRepository: InquiryRepository,
    private val userRepository: UserRepository
) {
    @Transactional(readOnly = true)
    fun getInquiries(pageable: Pageable): Page<InquiryResponse> {
        return inquiryRepository.findByIsDeletedFalseOrderByCreatedAtDesc(pageable)
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun getInquiriesByUser(userEmail: String, pageable: Pageable): Page<InquiryResponse> {

        val user = userRepository.findByEmail(userEmail)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: 이메일 $userEmail")

        return inquiryRepository.findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(user.id, pageable)
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun getInquiriesByCategory(category: InquiryCategory, pageable: Pageable): Page<InquiryResponse> {
        return inquiryRepository.findByCategoryAndIsDeletedFalseOrderByCreatedAtDesc(category, pageable)
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun getInquiriesByStatus(status: InquiryStatus, pageable: Pageable): Page<InquiryResponse> {
        return inquiryRepository.findByStatusAndIsDeletedFalseOrderByCreatedAtDesc(status, pageable)
            .map { it.toResponse() }
    }

    @Transactional
    fun createInquiry(userEmail: String, request: CreateInquiryRequest): InquiryResponse {
        val user = userRepository.findByEmail(userEmail)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: 이메일 $userEmail")

        val inquiry = Inquiry(
            user = user,
            title = request.title,
            content = request.content,
            category = request.category
        )

        val savedInquiry = inquiryRepository.save(inquiry)
        return savedInquiry.toResponse()
    }

    @Transactional
    fun updateInquiry(userEmail: String, inquiryId: Long, request: UpdateInquiryRequest): InquiryResponse {
        val inquiry = inquiryRepository.findById(inquiryId)
            .orElseThrow { NotFoundException("문의를 찾을 수 없습니다: ID $inquiryId") }

        val user = userRepository.findByEmail(userEmail)
            ?: throw NotFoundException("사용자를 찾을 수 없습니다: 이메일 $userEmail")

        if (inquiry.user.id != user.id) {
            throw IllegalStateException("다른 사용자의 문의를 수정할 수 없습니다")
        }

        if (inquiry.status != InquiryStatus.PENDING) {
            throw IllegalStateException("처리 중이거나 완료된 문의는 수정할 수 없습니다")
        }

        inquiry.title = request.title
        inquiry.content = request.content
        inquiry.category = request.category

        val updatedInquiry = inquiryRepository.save(inquiry)
        return updatedInquiry.toResponse()
    }

    @Transactional
    fun answerInquiry(inquiryId: Long, request: AnswerInquiryRequest): InquiryResponse {
        val inquiry = inquiryRepository.findById(inquiryId)
            .orElseThrow { NotFoundException("문의를 찾을 수 없습니다: ID $inquiryId") }

        inquiry.answer = request.answer
        inquiry.status = request.status

        val updatedInquiry = inquiryRepository.save(inquiry)
        return updatedInquiry.toResponse()
    }

    @Transactional
    fun deleteInquiry(userId: Long, inquiryId: Long) {
        val inquiry = inquiryRepository.findById(inquiryId)
            .orElseThrow { NotFoundException("문의를 찾을 수 없습니다: ID $inquiryId") }

        if (inquiry.user.id != userId) {
            throw IllegalStateException("다른 사용자의 문의를 삭제할 수 없습니다")
        }

        inquiry.isDeleted = true
        inquiryRepository.save(inquiry)
    }

    private fun Inquiry.toResponse() = InquiryResponse(
        id = id,
        userId = user.id,
        title = title,
        content = content,
        category = category,
        status = status,
        answer = answer,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun getInquiry(id: Long, email: String): InquiryResponse? {

        val inquiry = inquiryRepository.findById(id)
            .orElseThrow { NotFoundException("문의사항을 찾을 수 없습니다: ID $id") }

        return inquiry.toResponse()
    }
} 