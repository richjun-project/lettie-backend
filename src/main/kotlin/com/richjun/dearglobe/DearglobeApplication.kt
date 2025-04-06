package com.richjun.dearglobe

import com.richjun.dearglobe.config.jwt.JwtProperties
import io.github.cdimascio.dotenv.dotenv
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class DearglobeApplication

fun main(args: Array<String>) {
	// .env 파일 로드
	val dotenv = dotenv {
		directory = "./"
		ignoreIfMissing = false
	}

	// 환경 변수 설정
	System.setProperty("MAIL_USERNAME", dotenv["MAIL_USERNAME"])
	System.setProperty("MAIL_PASSWORD", dotenv["MAIL_PASSWORD"])
	System.setProperty("JWT_SECRET_KEY", dotenv["JWT_SECRET_KEY"])
	System.setProperty("AWS_ACCESS_KEY", dotenv["AWS_ACCESS_KEY"])
	System.setProperty("AWS_SECRET_KEY", dotenv["AWS_SECRET_KEY"])

	runApplication<DearglobeApplication>(*args)
}
