package com.richjun.dearglobe.domain.user

import com.richjun.dearglobe.domain.user.dto.ProfileResponse
import com.richjun.dearglobe.domain.user.dto.UpdateProfileRequest
import com.richjun.dearglobe.domain.user.dto.UpdateProfileResponse
import com.richjun.dearglobe.global.exception.UserNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository
) {
    @Transactional
    fun updateProfile(email: String, request: UpdateProfileRequest): UpdateProfileResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        user.updateProfile(
            gender = request.gender,
            age = request.age,
            bio = request.bio,
            profileImageUrl = request.profileImageUrl,
            interests = request.interests
        )

        return UpdateProfileResponse()
    }

    @Transactional(readOnly = true)
    fun getProfile(email: String): ProfileResponse {
        val user = userRepository.findByEmail(email)
            ?: throw UserNotFoundException()

        return ProfileResponse(
            email = user.getEmail(),
            nickname = user.nickname,
            gender = user.gender,
            age = user.age,
            bio = user.bio,
            profileImageUrl = user.profileImageUrl,
            interests = user.interests
        )
    }
} 