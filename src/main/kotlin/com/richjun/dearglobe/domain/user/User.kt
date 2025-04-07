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

    @Column
    var country: String? = null,

    @Column
    var countryFlag: String? = null,

    @Column
    var isProfileCreated: Boolean = false,


    @ElementCollection
    @CollectionTable(
        name = "user_languages",
        joinColumns = [JoinColumn(name = "user_id")]
    )
    @Column(name = "language")
    var languages: List<String>? = null,

    @Column
    var occupation: String? = null,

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


    @ElementCollection
    @CollectionTable(
        name = "user_characters",
        joinColumns = [JoinColumn(name = "user_id")]
    )
    @Column(name = "characters")
    var characters: MutableSet<String> = mutableSetOf(),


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
        nickname: String? = null,
        gender: Gender? = null,
        age: Int? = null,
        country: String? = null,
        countryFlag: String? = null,
        languages: List<String>? = null,
        occupation: String? = null,
        bio: String? = null,
        profileImageUrl: String? = null,
        interests: Set<String>? = null,
        characters: Set<String>? = null
    ) {
        nickname?.let { this.nickname = it }
        this.gender = gender
        this.age = age
        this.country = country
        this.countryFlag = countryFlag
        this.languages = languages
        this.occupation = occupation
        this.bio = bio
        profileImageUrl?.let { this.profileImageUrl = it }

        interests?.let {
            this.interests.clear()
            this.interests.addAll(it)
        }
        characters?.let {
            this.characters.clear()
            this.characters.addAll(it)
        }
    }

    fun createProfile(
        gender: Gender?,
        age: Int?,
        bio: String?,
        profileImageUrl: String?,
        interests: Set<String>,
        characters: Set<String>
    ) {
        this.gender = gender
        this.age = age
        this.bio = bio
        this.profileImageUrl = profileImageUrl
        this.interests = interests.toMutableSet()
        this.characters = characters.toMutableSet()
    }

    fun updateIsProfileCreated(isCreated: Boolean) {
        this.isProfileCreated = isCreated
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