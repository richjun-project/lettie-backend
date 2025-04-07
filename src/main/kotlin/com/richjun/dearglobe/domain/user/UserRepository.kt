package com.richjun.dearglobe.domain.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun existsByEmail(email: String): Boolean
    fun existsByCountryCodeAndPhoneNumber(countryCode: String, phoneNumber: String): Boolean
    fun findByRefreshToken(refreshToken: String): User?
    fun findByCountryCodeAndPhoneNumber(countryCode: String, phoneNumber: String): User?
} 