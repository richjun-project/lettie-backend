package com.richjun.dearglobe.domain.user

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService

interface EmailBasedUserDetailsService : UserDetailsService {
    fun loadUserByEmail(email: String): UserDetails
} 