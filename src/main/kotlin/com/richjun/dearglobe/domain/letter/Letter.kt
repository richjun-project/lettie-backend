package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.conversation.Conversation
import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(name = "letters")
class Letter(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id")
    val conversation: Conversation? = null,

    @Column(nullable = false)
    var country: String,

    @Column(nullable = false)
    var countryFlag: String,

    @Column(nullable = false)
    var occupation: String,

    @ElementCollection
    @CollectionTable(
        name = "letter_hobbies",
        joinColumns = [JoinColumn(name = "letter_id")]
    )
    @Column(name = "hobby")
    var hobbies: MutableSet<String> = mutableSetOf(),

    @Column(nullable = false)
    var exchangeCount: Int = 0,

    @Column
    var isPublic: Boolean = true,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) 