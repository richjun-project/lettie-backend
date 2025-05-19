package com.richjun.dearglobe.domain.letter

import com.fasterxml.jackson.databind.ObjectMapper
import com.richjun.dearglobe.domain.letter.dto.CreateLetterRequest
import com.richjun.dearglobe.domain.letter.dto.ReplyLetterRequest
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.domain.letter.LetterRepository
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
class LetterControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var letterRepository: LetterRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    private lateinit var testUser: User
    private lateinit var otherUser: User

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
        letterRepository.deleteAll()
        
        testUser = TestUtil.createTestUser(
            userRepository,
            passwordEncoder,
            email = "test@example.com"
        )
        
        otherUser = TestUtil.createTestUser(
            userRepository,
            passwordEncoder,
            email = "other@example.com",
            nickname = "다른유저"
        )
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `편지 작성 성공 테스트`() {
        val createRequest = CreateLetterRequest(
            title = "테스트 편지",
            content = "테스트 내용입니다.",
            tags = setOf("일상", "고민"),
            isPublic = true
        )

        mockMvc.perform(
            post("/api/v1/letters")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("테스트 편지"))
            .andExpect(jsonPath("$.content").value("테스트 내용입니다."))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `편지 목록 조회 성공 테스트`() {
        // given
        val letter = Letter(
            title = "테스트 편지",
            content = "테스트 내용입니다.",
            user = testUser,
            tags = mutableSetOf("일상", "고민"),
            isPublic = true
        )
        letterRepository.save(letter)

        // when & then
        mockMvc.perform(get("/api/v1/letters"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].title").value("테스트 편지"))
            .andExpect(jsonPath("$[0].content").value("테스트 내용입니다."))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `편지 상세 조회 성공 테스트`() {
        // given
        val letter = Letter(
            title = "테스트 편지",
            content = "테스트 내용입니다.",
            user = testUser,
            tags = mutableSetOf("일상", "고민"),
            isPublic = true
        )
        val savedLetter = letterRepository.save(letter)

        // when & then
        mockMvc.perform(get("/api/v1/letters/${savedLetter.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("테스트 편지"))
            .andExpect(jsonPath("$.content").value("테스트 내용입니다."))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `편지 삭제 성공 테스트`() {
        // given
        val letter = Letter(
            title = "테스트 편지",
            content = "테스트 내용입니다.",
            user = testUser,
            tags = mutableSetOf("일상", "고민"),
            isPublic = true
        )
        val savedLetter = letterRepository.save(letter)

        // when & then
        mockMvc.perform(delete("/api/v1/letters/${savedLetter.id}"))
            .andExpect(status().isOk)
    }

    @Test
    @WithMockUser(username = "other@example.com")
    fun `다른 사용자의 편지에 답장 성공 테스트`() {
        // given
        val originalLetter = Letter(
            title = "원본 편지",
            content = "원본 내용입니다.",
            user = testUser,
            tags = mutableSetOf("일상", "고민"),
            isPublic = true
        )
        val savedOriginalLetter = letterRepository.save(originalLetter)

        val replyRequest = ReplyLetterRequest(
            title = "답장 편지",
            content = "답장 내용입니다."
        )

        // when & then
        mockMvc.perform(
            post("/api/v1/letters/${savedOriginalLetter.id}/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(replyRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("답장 편지"))
            .andExpect(jsonPath("$.content").value("답장 내용입니다."))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `자신의 편지에 답장 실패 테스트`() {
        // given
        val originalLetter = Letter(
            title = "원본 편지",
            content = "원본 내용입니다.",
            user = testUser,
            tags = mutableSetOf("일상", "고민"),
            isPublic = true
        )
        val savedOriginalLetter = letterRepository.save(originalLetter)

        val replyRequest = ReplyLetterRequest(
            title = "답장 편지",
            content = "답장 내용입니다."
        )

        // when & then
        mockMvc.perform(
            post("/api/v1/letters/${savedOriginalLetter.id}/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(replyRequest))
        )
            .andExpect(status().isForbidden)
    }
} 