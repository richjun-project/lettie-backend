package com.richjun.dearglobe.global.service

import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets

@Service
class EmailService(
    private val mailSender: JavaMailSender
) {
    fun sendEmail(to: String, subject: String, content: String) {
        val message = mailSender.createMimeMessage()
        val helper = MimeMessageHelper(message, StandardCharsets.UTF_8.name())
        
        helper.setTo(to)
        helper.setSubject(subject)
        helper.setText(content, true)
        
        mailSender.send(message)
    }

    fun sendPasswordResetEmail(to: String, temporaryPassword: String) {
        val subject = "[DearGlobe] 임시 비밀번호가 발급되었습니다"
        val content = """
            <div style="margin:100px;">
                <h1>임시 비밀번호 발급</h1>
                <br>
                <p>아래의 임시 비밀번호로 로그인하신 후, 반드시 비밀번호를 변경해 주세요.</p>
                <br>
                <div style="padding:10px; background-color:#f4f4f4; border-radius:5px;">
                    <p style="font-size:130%">임시 비밀번호: <strong>$temporaryPassword</strong></p>
                </div>
                <br>
                <p>보안을 위해 로그인 후 즉시 비밀번호를 변경하시기 바랍니다.</p>
            </div>
        """.trimIndent()

        sendEmail(to, subject, content)
    }
} 