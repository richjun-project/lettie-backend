package com.richjun.dearglobe

import com.richjun.dearglobe.config.jwt.JwtProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties::class)
class DearglobeApplication

fun main(args: Array<String>) {
	runApplication<DearglobeApplication>(*args)
}
