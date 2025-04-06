package com.richjun.dearglobe.domain.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ContactInfoRepository : JpaRepository<ContactInfo, Long> {
    fun findByUserId(userId: Long): ContactInfo?
} 