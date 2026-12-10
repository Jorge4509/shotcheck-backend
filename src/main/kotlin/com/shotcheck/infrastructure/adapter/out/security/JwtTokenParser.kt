package com.shotcheck.infrastructure.adapter.out.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.UUID

@Component
class JwtTokenParser(
    @Value("\${app.security.jwt.secret}") private val secret: String
) {
    private val key by lazy {
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size >= 32) { "JWT_SECRET must be at least 32 bytes" }
        Keys.hmacShaKeyFor(bytes)
    }

    fun parse(token: String): Claims =
        Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload

    fun extractUserId(claims: Claims): UUID = UUID.fromString(claims.subject)
    fun extractRole(claims: Claims): String? = claims["role"] as? String
}
