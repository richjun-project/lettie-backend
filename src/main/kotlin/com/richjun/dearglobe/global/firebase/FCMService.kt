package com.richjun.dearglobe.global.firebase

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class FCMService(
    private val firebaseMessaging: FirebaseMessaging
) {
    private val logger = LoggerFactory.getLogger(FCMService::class.java)

    /**
     * 특정 사용자에게 푸시 알림을 전송합니다.
     * @param token 사용자의 FCM 토큰
     * @param title 알림 제목
     * @param body 알림 내용
     * @param data 추가 데이터 맵 (선택)
     * @return 전송 성공 여부
     */
    fun sendPushNotification(
        token: String,
        title: String,
        body: String,
        data: Map<String, String> = mapOf()
    ): Boolean {
        if (token.isBlank()) {
            logger.info("FCM 토큰이 없어 알림 전송을 건너뜁니다.")
            return false
        }


        try {
            val notificationBuilder = Notification.builder()
                .setTitle(title)
                .setBody(body)

            val messageBuilder = Message.builder()
                .setToken(token)
                .setNotification(notificationBuilder.build())

            // 추가 데이터가 있는 경우 추가
            if (data.isNotEmpty()) {
                messageBuilder.putAllData(data)
            }

            // 메시지 전송
            val response = firebaseMessaging.send(messageBuilder.build())
            logger.info("FCM 알림 전송 성공: ${response}")
            return true
        } catch (e: Exception) {
            logger.error("FCM 알림 전송 중 오류 발생: ${e.message}", e)
            return false
        }
    }

    /**
     * 여러 사용자에게 동일한 알림을 전송합니다.
     * @param tokens 사용자들의 FCM 토큰 목록
     * @param title 알림 제목
     * @param body 알림 내용
     * @param data 추가 데이터 맵 (선택)
     * @return 전송 성공한 토큰 수
     */
    fun sendMulticastPushNotification(
        tokens: List<String>,
        title: String,
        body: String,
        data: Map<String, String> = mapOf()
    ): Int {
        val validTokens = tokens.filter { it.isNotBlank() }
        if (validTokens.isEmpty()) {
            logger.info("유효한 FCM 토큰이 없어 알림 전송을 건너뜁니다.")
            return 0
        }

        var successCount = 0
        validTokens.forEach { token ->
            val success = sendPushNotification(token, title, body, data)
            if (success) successCount++
        }
        
        logger.info("멀티캐스트 FCM 알림 전송 결과: ${successCount}/${validTokens.size} 성공")
        return successCount
    }
} 