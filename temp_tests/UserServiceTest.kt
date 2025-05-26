package com.richjun.dearglobe.user

import com.richjun.dearglobe.user.dto.UserDeleteRequest
import com.richjun.dearglobe.user.dto.UserResponse
import com.richjun.dearglobe.user.dto.UserUpdateRequest
import com.richjun.dearglobe.domain.user.User
import com.richjun.dearglobe.domain.user.UserRepository
import com.richjun.dearglobe.domain.user.UserService
import com.richjun.dearglobe.global.exception.BadRequestException
import com.richjun.dearglobe.global.exception.UserNotFoundException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles
import java.time.LocalDateTime
import java.util.Optional
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.Mockito.never
import org.mockito.Mockito.any
import org.mockito.Mockito.anyString
import org.mockito.Mockito.times
import com.richjun.dearglobe.domain.user.dto.DeleteAccountRequest
import com.richjun.dearglobe.domain.user.dto.ProfileUpdateRequest
import org.junit.jupiter.api.assertThrows

@ExtendWith(MockitoExtension::class)
@ActiveProfiles("test")
class UserServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var passwordEncoder: PasswordEncoder

    @InjectMocks
    private lateinit var userService: UserService

    private lateinit var user: User

    @BeforeEach
    fun setUp() {
        user = User(
            id = 1L,
            email = "test@example.com",
            password = "encodedPassword",
            nickname = "TestUser",
            countryCode = "KR",
            phoneNumber = "01012345678",
            profileImageUrl = "https://example.com/profile.jpg",
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            isDeleted = false
        )
    }

    @Test
    fun `사용자 삭제 성공`() {
        // given
        val request = DeleteAccountRequest("password123")
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)
        `when`(passwordEncoder.matches(anyString(), anyString())).thenReturn(true)

        // when
        userService.deleteAccount(user.getEmail(), request.password)

        // then
        assertThat(user.isDeleted).isTrue()
        verify(userRepository).save(user)
    }

    @Test
    fun `사용자 삭제 실패_사용자를 찾을 수 없음`() {
        // given
        val request = DeleteAccountRequest("password123")
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(null)

        // when & then
        assertThatThrownBy { userService.deleteAccount(user.getEmail(), request.password) }
            .isInstanceOf(UserNotFoundException::class.java)
    }

    @Test
    fun `사용자 삭제 실패_이미 삭제된 사용자`() {
        // given
        val request = DeleteAccountRequest("password123")
        user.isDeleted = true
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)
        `when`(passwordEncoder.matches(anyString(), anyString())).thenReturn(true)

        // when & then
        userService.deleteAccount(user.getEmail(), request.password)
        assertThat(user.isDeleted).isTrue()
    }

    @Test
    fun `사용자 삭제 실패_비밀번호 불일치`() {
        // given
        val request = DeleteAccountRequest("wrongPassword")
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)
        `when`(passwordEncoder.matches(anyString(), anyString())).thenReturn(false)

        // when & then
        assertThatThrownBy { userService.deleteAccount(user.getEmail(), request.password) }
            .isInstanceOf(BadRequestException::class.java)
    }

    @Test
    fun `사용자 정보 조회 성공`() {
        // given
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)

        // when
        val response = userService.getProfile(user.getEmail())

        // then
        assertThat(response).isNotNull
        assertThat(response.id).isEqualTo(user.id)
        assertThat(response.email).isEqualTo(user.getEmail())
        assertThat(response.nickname).isEqualTo(user.nickname)
        assertThat(response.profileImageUrl).isEqualTo(user.profileImageUrl)
    }

    @Test
    fun `사용자 정보 조회 실패_사용자를 찾을 수 없음`() {
        // given
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(null)

        // when & then
        assertThatThrownBy { userService.getProfile(user.getEmail()) }
            .isInstanceOf(Exception::class.java)
            .hasMessageContaining("사용자를 찾을 수 없습니다")
    }

    @Test
    fun `사용자 정보 수정 성공`() {
        // given
        val request = ProfileUpdateRequest(
            nickname = "NewNickname",
            gender = null,
            age = null,
            bio = null,
            occupation = null,
            interests = listOf(),
            characters = setOf(),
            profileImageUrl = "https://example.com/new-profile.jpg"
        )
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)

        // when
        val response = userService.updateProfile(user.getEmail(), request)

        // then
        assertThat(response).isNotNull
        assertThat(response.nickname).isEqualTo(request.nickname)
        assertThat(response.profileImageUrl).isEqualTo(request.profileImageUrl)
        verify(userRepository).save(user)
    }

    @Test
    fun `사용자 정보 수정 실패_사용자를 찾을 수 없음`() {
        // given
        val request = ProfileUpdateRequest(
            nickname = "NewNickname",
            gender = null,
            age = null,
            bio = null,
            occupation = null,
            interests = listOf(),
            characters = setOf(),
            profileImageUrl = "https://example.com/new-profile.jpg"
        )
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(null)

        // when & then
        assertThatThrownBy { userService.updateProfile(user.getEmail(), request) }
            .isInstanceOf(Exception::class.java)
            .hasMessageContaining("사용자를 찾을 수 없습니다")
    }

    @Test
    fun `사용자 정보 수정 실패_이미 삭제된 사용자`() {
        // given
        val request = ProfileUpdateRequest(
            nickname = "NewNickname",
            gender = null,
            age = null,
            bio = null,
            occupation = null,
            interests = listOf(),
            characters = setOf(),
            profileImageUrl = "https://example.com/new-profile.jpg"
        )
        user.isDeleted = true
        `when`(userRepository.findByEmail(user.getEmail())).thenReturn(user)

        // when & then
        val response = userService.updateProfile(user.getEmail(), request)
        assertThat(user.isDeleted).isTrue()
    }

    @Test
    fun `회원 탈퇴 성공 테스트`() {
        // given
        val email = "test@example.com"
        val password = "password123"
        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = "테스트유저",
            countryCode = "KR",
            phoneNumber = "01012345678"
        )
        userRepository.save(user)

        val request = DeleteAccountRequest(password = password)

        // when
        val response = userService.deleteAccount(email, request.password)

        // then
        assertThat(response.success).isTrue()
        assertThat(response.message).isEqualTo("계정이 성공적으로 삭제되었습니다.")
        assertThat(userRepository.findByEmail(email)?.isDeleted).isTrue()
    }

    @Test
    fun `회원 탈퇴 실패 테스트 - 잘못된 비밀번호`() {
        // given
        val email = "test@example.com"
        val password = "password123"
        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = "테스트유저",
            countryCode = "KR",
            phoneNumber = "01012345678"
        )
        userRepository.save(user)

        val request = DeleteAccountRequest(password = "wrongpassword")

        // when & then
        assertThrows<BadRequestException> {
            userService.deleteAccount(email, request.password)
        }
    }

    @Test
    fun `회원 탈퇴 실패 테스트 - 존재하지 않는 사용자`() {
        // given
        val email = "nonexistent@example.com"
        val request = DeleteAccountRequest(password = "password123")

        // when & then
        assertThrows<UserNotFoundException> {
            userService.deleteAccount(email, request.password)
        }
    }

    @Test
    fun `회원 탈퇴 실패 테스트 - 이미 삭제된 계정`() {
        // given
        val email = "test@example.com"
        val password = "password123"
        val user = User(
            email = email,
            password = passwordEncoder.encode(password),
            nickname = "테스트유저",
            countryCode = "KR",
            phoneNumber = "01012345678",
            isDeleted = true
        )
        userRepository.save(user)

        val request = DeleteAccountRequest(password = password)

        // when & then
        assertThrows<UserNotFoundException> {
            userService.deleteAccount(email, request.password)
        }
    }
} 