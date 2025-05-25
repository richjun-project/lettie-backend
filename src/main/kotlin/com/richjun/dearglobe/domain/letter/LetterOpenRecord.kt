package com.richjun.dearglobe.domain.letter

import com.richjun.dearglobe.domain.user.User
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime

@Entity
@Table(
    name = "letter_open_records", 
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "letter_id"])],
    indexes = [
        Index(name = "idx_letter_open_letter_id", columnList = "letter_id")
    ]
)
class LetterOpenRecord(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "letter_id", nullable = false)
    val letter: Letter,

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    val openedAt: LocalDateTime = LocalDateTime.now()
) 