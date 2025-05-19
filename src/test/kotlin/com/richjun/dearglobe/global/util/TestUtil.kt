package com.richjun.dearglobe.global.util

import com.richjun.dearglobe.domain.user.Gender
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder

object TestUtil {
    fun createTestUser(
        userRepository: UserRepository,
        passwordEncoder: PasswordEncoder,
        email: String = "test@example.com",
        password: String = "password123",
        nickname: String = "테스트유저",
        countryCode: String = "KR",
        phoneNumber: String = "01012345678"
    ): User {
        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = nickname,
            countryCode = countryCode,
            phoneNumber = phoneNumber,
            gender = Gender.MALE,
            age = 25,
            isProfileCreated = true
        )
        return userRepository.save(user)
    }

    fun createTestUserWithProfile(
        userRepository: UserRepository,
        passwordEncoder: PasswordEncoder,
        email: String = "test@example.com",
        password: String = "password123",
        nickname: String = "테스트유저",
        countryCode: String = "KR",
        phoneNumber: String = "01012345678",
        gender: Gender = Gender.MALE,
        age: Int = 25,
        bio: String = "테스트 소개",
        occupation: String = "개발자",
        interests: Set<String> = setOf("영화", "음악"),
        characters: Set<String> = setOf("성실한", "창의적인")
    ): User {
        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = nickname,
            countryCode = countryCode,
            phoneNumber = phoneNumber,
            gender = gender,
            age = age,
            isProfileCreated = true,
            bio = bio,
            occupation = occupation
        )
        user.interests.addAll(interests)
        user.characters.addAll(characters)
        return userRepository.save(user)
    }
} 