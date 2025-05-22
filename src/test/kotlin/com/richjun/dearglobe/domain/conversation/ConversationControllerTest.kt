package com.richjun.dearglobe.domain.conversation

import com.fasterxml.jackson.databind.ObjectMapper
import com.richjun.dearglobe.domain.conversation.dto.BlockConversationRequest
import com.richjun.dearglobe.domain.conversation.dto.BlockReasonRequest
import com.richjun.dearglobe.domain.conversation.dto.BlockReasonType
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.domain.conversation.ConversationRepository
import com.richjun.dearglobe.domain.letter.Letter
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
import com.richjun.dearglobe.domain.conversation.block.BlockConversationRequest
import com.richjun.dearglobe.domain.user.block.BlockReasonRequest
import com.richjun.dearglobe.domain.user.block.BlockReasonType

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConversationControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var conversationRepository: ConversationRepository

    @Autowired
    private lateinit var letterRepository: LetterRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    private lateinit var testUser: User
    private lateinit var otherUser: User
    private lateinit var conversation: Conversation

    @BeforeEach
    fun setUp() {
        userRepository.deleteAll()
        conversationRepository.deleteAll()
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

        // 테스트용 대화 생성
        conversation = Conversation(
            user = testUser,
            partner = otherUser,
            exchangeCount = 0
        )
        conversationRepository.save(conversation)
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `대화 목록 조회 성공 테스트`() {
        mockMvc.perform(get("/api/v1/conversations"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(conversation.id))
            .andExpect(jsonPath("$[0].partnerName").value(otherUser.nickname))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `대화 상세 조회 성공 테스트`() {
        // given
        val letter = Letter(
            title = "테스트 편지",
            content = "테스트 내용입니다.",
            user = testUser,
            conversation = conversation,
            tags = mutableSetOf("일상", "고민"),
            isPublic = false,
            isReply = true
        )
        letterRepository.save(letter)

        // when & then
        mockMvc.perform(get("/api/v1/conversations/${conversation.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(conversation.id))
            .andExpect(jsonPath("$.partnerName").value(otherUser.nickname))
            .andExpect(jsonPath("$.letters[0].title").value("테스트 편지"))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `대화 차단 성공 테스트`() {
        val blockRequest = BlockConversationRequest(
            conversationId = conversation.id,
            blockReason = BlockReasonRequest(
                reasonType = BlockReasonType.HARASSMENT,
                detailReason = "부적절한 언행"
            )
        )

        mockMvc.perform(
            post("/api/v1/conversations/${conversation.id}/block")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(blockRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.isBlocked").value(true))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `대화 차단 해제 성공 테스트`() {
        // given
        conversation.isBlocked = true
        conversation.blockedBy = testUser.id
        conversationRepository.save(conversation)

        // when & then
        mockMvc.perform(post("/api/v1/conversations/${conversation.id}/unblock"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.isBlocked").value(false))
    }

    @Test
    @WithMockUser(username = "test@example.com")
    fun `대화 삭제 성공 테스트`() {
        mockMvc.perform(delete("/api/v1/conversations/${conversation.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.message").value("대화가 삭제되었습니다"))
    }

    @Test
    @WithMockUser(username = "other@example.com")
    fun `다른 사용자의 대화 조회 실패 테스트`() {
        mockMvc.perform(get("/api/v1/conversations/${conversation.id}"))
            .andExpect(status().isNotFound)
    }
} 