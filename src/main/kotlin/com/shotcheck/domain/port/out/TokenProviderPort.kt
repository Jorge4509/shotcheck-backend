package com.shotcheck.domain.port.out

import java.util.UUID

data class TokenClaims(
    val userId: UUID,
    val email: String,
    val role: String
)

interface TokenProviderPort {
    fun generate(claims: TokenClaims): String
}
