package com.richjun.dearglobe.config.jwt

import com.richjun.dearglobe.domain.user.EmailBasedUserDetailsService
import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

@Component
class JwtTokenProvider(
    private val jwtProperties: JwtProperties,
    private val userDetailsService: EmailBasedUserDetailsService
) {
    // 안전한 키 생성 (SignatureAlgorithm.HS256에 맞는 최소 256비트 키)
    private val secretKey: SecretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256)

    fun createAccessToken(email: String): String {
        return createToken(email, jwtProperties.accessTokenExpiration)
    }

    fun createRefreshToken(email: String): String {
        return createToken(email, jwtProperties.refreshTokenExpiration)
    }

    private fun createToken(email: String, expiration: Long): String {
        val claims: Claims = Jwts.claims().setSubject(email)
        val now = Date()
        val expirationDate = Date(now.time + expiration)

        return Jwts.builder()
            .setClaims(claims)
            .setIssuedAt(now)
            .setExpiration(expirationDate)
            .signWith(secretKey, SignatureAlgorithm.HS256)
            .compact()
    }

    fun getAuthentication(token: String): Authentication {
        val claims: Claims = getClaims(token)
        val userDetails = userDetailsService.loadUserByEmail(claims.subject)
        return UsernamePasswordAuthenticationToken(userDetails, "", userDetails.authorities)
    }

    fun validateToken(token: String): Boolean {
        try {
            getClaims(token)
            return true
        } catch (e: Exception) {
            when (e) {
                is SecurityException,
                is MalformedJwtException,
                is ExpiredJwtException,
                is UnsupportedJwtException,
                is IllegalArgumentException -> return false
                else -> throw e
            }
        }
    }

    private fun getClaims(token: String): Claims {
        return Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build()
            .parseClaimsJws(token)
            .body
    }

    fun getEmail(token: String): String {
        return getClaims(token).subject
    }
} 