package com.shotcheck.domain.port.out

import java.time.Instant

data class OtpRecord(
    val email: String,
    val code: String,
    val expiresAt: Instant
)

interface OtpRepositoryPort {
    fun save(email: String, code: String, expiresAt: Instant)
    fun find(email: String): OtpRecord?
    fun delete(email: String)
}
