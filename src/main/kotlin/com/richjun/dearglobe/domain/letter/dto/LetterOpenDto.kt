package com.richjun.dearglobe.domain.letter.dto

data class LetterOpenRequest(
    val letterId: Long
)

data class LetterOpenResponse(
    val letterId: Long,
    val success: Boolean,
    val message: String
) 