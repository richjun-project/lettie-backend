package com.richjun.dearglobe.domain.user

import jakarta.persistence.*
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(unique = true)
    private var email: String,

    private var password: String,

    @Column(nullable = false)
    private var nickname: String,

    @Column(name = "country_code", nullable = false)
    private var countryCode: String,

    @Column(name = "phone_number", nullable = false)
    private var phoneNumber: String,

    @Enumerated(EnumType.STRING)
    private var role: Role = Role.USER,

    @Column(nullable = true)
    private var refreshToken: String? = null
) : UserDetails {

    fun updateRefreshToken(refreshToken: String?) {
        this.refreshToken = refreshToken
    }

    fun updatePassword(newPassword: String) {
        this.password = newPassword
    }

    fun getRefreshToken(): String? = refreshToken

    fun getEmail(): String = email

    fun getNickname(): String = nickname

    fun getCountryCode(): String = countryCode

    fun getPhoneNumber(): String = phoneNumber

    override fun getAuthorities(): Collection<GrantedAuthority> =
        listOf(SimpleGrantedAuthority("ROLE_${role.name}"))

    override fun getPassword(): String = password

    override fun getUsername(): String = email

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = true
}

enum class Role {
    USER, ADMIN
} 