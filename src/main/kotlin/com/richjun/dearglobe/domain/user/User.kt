package com.richjun.dearglobe.domain.user

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Column(nullable = false, unique = true)
    private val email: String,

    @Column(nullable = false)
    private var password: String,

    @Column(nullable = false)
    var nickname: String,

    @Column(nullable = false)
    var countryCode: String,

    @Column(nullable = false)
    var phoneNumber: String,

    @Column
    var refreshToken: String? = null,

    @Enumerated(EnumType.STRING)
    @Column
    var gender: Gender? = null,

    @Column
    var age: Int? = null,

    @Column(columnDefinition = "TEXT")
    var bio: String? = null,

    @Column
    var profileImageUrl: String? = null,

    @ElementCollection
    @CollectionTable(
        name = "user_interests",
        joinColumns = [JoinColumn(name = "user_id")]
    )
    @Column(name = "interest")
    var interests: MutableSet<String> = mutableSetOf(),

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) : UserDetails {

    fun updateRefreshToken(refreshToken: String?) {
        this.refreshToken = refreshToken
    }

    fun updatePassword(newPassword: String) {
        this.password = newPassword
    }

    fun getEmail(): String = email

    fun updateProfile(
        gender: Gender?,
        age: Int?,
        bio: String?,
        profileImageUrl: String?,
        interests: Set<String>
    ) {
        this.gender = gender
        this.age = age
        this.bio = bio
        this.profileImageUrl = profileImageUrl
        this.interests.clear()
        this.interests.addAll(interests)
    }

    override fun getAuthorities(): Collection<GrantedAuthority> =
        listOf(SimpleGrantedAuthority("ROLE_USER"))

    override fun getPassword(): String = password

    override fun getUsername(): String = email

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = true
}

enum class Gender {
    MALE, FEMALE
}

enum class Role {
    USER, ADMIN
} 