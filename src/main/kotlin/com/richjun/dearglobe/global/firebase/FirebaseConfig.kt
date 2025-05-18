package com.richjun.dearglobe.global.firebase

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.ClassPathResource
import java.io.IOException

@Configuration
class FirebaseConfig {
    private val logger = LoggerFactory.getLogger(FirebaseConfig::class.java)

    @Value("\${firebase.config-path}")
    private lateinit var firebaseConfigPath: String

    @Bean
    fun firebaseMessaging(): FirebaseMessaging {
        try {
            val resource = ClassPathResource(firebaseConfigPath)
            val inputStream = resource.inputStream

            val options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(inputStream))
                .build()

            // Firebase 앱이 이미 초기화되었는지 확인
            val existingApp = FirebaseApp.getApps().firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            val app = existingApp ?: FirebaseApp.initializeApp(options)
            
            logger.info("Firebase 앱이 성공적으로 초기화되었습니다.")
            return FirebaseMessaging.getInstance(app)
        } catch (e: IOException) {
            logger.error("Firebase 구성 파일을 로드할 수 없습니다: ${e.message}", e)
            throw RuntimeException("Firebase 설정 초기화 실패", e)
        }
    }
} 