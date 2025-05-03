package com.richjun.dearglobe.domain.user

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class CustomUserDetails(
    private val user: User
) : UserDetails {

    override fun getAuthorities(): Collection<GrantedAuthority> = user.authorities

    override fun getPassword(): String = user.password

    override fun getUsername(): String = user.getEmail()

    override fun isAccountNonExpired(): Boolean = user.isAccountNonExpired

    override fun isAccountNonLocked(): Boolean = user.isAccountNonLocked

    override fun isCredentialsNonExpired(): Boolean = user.isCredentialsNonExpired

    override fun isEnabled(): Boolean = user.isEnabled

    fun getUser(): User = user

    fun getEmail(): String = user.getEmail()
} 