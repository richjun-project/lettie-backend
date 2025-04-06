package com.richjun.dearglobe.config.jwt

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding
import org.springframework.boot.context.properties.bind.DefaultValue
import org.springframework.boot.context.properties.bind.Name

@ConfigurationProperties(prefix = "jwt")
data class JwtProperties @ConstructorBinding constructor(
    @Name("secret-key") val secretKey: String,
    @Name("access-token-expiration") val accessTokenExpiration: Long,
    @Name("refresh-token-expiration") val refreshTokenExpiration: Long
) 