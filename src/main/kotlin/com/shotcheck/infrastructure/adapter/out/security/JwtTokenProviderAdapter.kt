package com.shotcheck.infrastructure.adapter.out.security

import com.shotcheck.domain.port.out.TokenClaims
import com.shotcheck.domain.port.out.TokenProviderPort
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date

@Component
class JwtTokenProviderAdapter(
    @Value("\${app.security.jwt.secret}") private val secret: String,
    @Value("\${app.security.jwt.expiration-ms}") private val expirationMs: Long
) : TokenProviderPort {

    private val key by lazy {
        // jjwt requires sufficient key length for HS256
        val bytes = secret.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size >= 32) { "JWT_SECRET must be at least 32 bytes" }
        Keys.hmacShaKeyFor(bytes)
    }

    override fun generate(claims: TokenClaims): String {
        val now = Instant.now()
        return Jwts.builder()
            .subject(claims.userId.toString())
            .claim("email", claims.email)
            .claim("role", claims.role)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(expirationMs)))
            .signWith(key)
            .compact()
    }
}
