package com.richjun.dearglobe.domain.letter

import com.querydsl.core.annotations.QueryEntity
import com.richjun.dearglobe.domain.conversation.Conversation
import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "letters",
    indexes = [
        Index(name = "idx_letter_user_id", columnList = "user_id"),
        Index(name = "idx_letter_conversation_id", columnList = "conversation_id"),
        Index(name = "idx_letter_public_created", columnList = "isPublic, createdAt"),
        Index(name = "idx_letter_deleted", columnList = "isDeleted")
    ]
)
@QueryEntity
class Letter(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var content: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var letterType: LetterType = LetterType.TEXT,

    @Column
    var imageUrl: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id")
    var conversation: Conversation? = null,

    @ElementCollection
    @CollectionTable(
        name = "letter_tags",
        joinColumns = [JoinColumn(name = "letter_id")]
    )
    @Column(name = "tag")
    var tags: MutableSet<String> = mutableSetOf(),

    @Column(nullable = false)
    var exchangeCount: Int = 0,

    @Column
    var isPublic: Boolean = true,

    @Column
    var isReply: Boolean = false,

    @Column(nullable = false)
    var isDeleted: Boolean = false,

    @Version
    var version: Long = 0,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @UpdateTimestamp
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) 