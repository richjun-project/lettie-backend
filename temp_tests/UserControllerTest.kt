package com.richjun.dearglobe.domain.user

import com.fasterxml.jackson.databind.ObjectMapper
import com.richjun.dearglobe.domain.user.dto.*
import com.richjun.dearglobe.global.util.TestUtil
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    private lateinit var testUser: User

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
        testUser = TestUtil.createTestUser(userRepository, passwordEncoder)
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `프로필 조회 성공 테스트`() {
        mockMvc.perform(get("/api/v1/profile"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(testUser.id))
            .andExpect(jsonPath("$.email").value(testUser.getEmail()))
            .andExpect(jsonPath("$.nickname").value(testUser.nickname))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `프로필 업데이트 성공 테스트`() {
        val updateRequest = ProfileUpdateRequest(
            nickname = "새로운닉네임",
            gender = "MALE",
            age = 30,
            bio = "새로운 소개",
            occupation = "새로운 직업",
            interests = listOf("독서", "여행"),
            characters = setOf("친절한", "책임감있는"),
            profileImageUrl = "https://example.com/new-image.jpg"
        )

        mockMvc.perform(
            put("/api/v1/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.profile.nickname").value("새로운닉네임"))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `알림 설정 조회 성공 테스트`() {
        mockMvc.perform(get("/api/v1/notification-settings"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.newLetterNotification").exists())
            .andExpect(jsonPath("$.contactExchangeNotification").exists())
            .andExpect(jsonPath("$.systemNotification").exists())
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `알림 설정 업데이트 성공 테스트`() {
        val updateRequest = NotificationSettingsUpdateRequest(
            newLetterNotification = true,
            contactExchangeNotification = true,
            systemNotification = true
        )

        mockMvc.perform(
            put("/api/v1/notification-settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.newLetterNotification").value(true))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `회원 탈퇴 성공 테스트`() {
        val deleteRequest = DeleteAccountRequest(
            password = "password123"
        )

        mockMvc.perform(
            delete("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("회원 탈퇴가 완료되었습니다"))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `회원 탈퇴 실패 테스트 - 잘못된 비밀번호`() {
        val deleteRequest = DeleteAccountRequest(
            password = "wrongpassword"
        )

        mockMvc.perform(
            delete("/api/v1/account")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteRequest))
        )
            .andExpect(status().isBadRequest)
    }
} 