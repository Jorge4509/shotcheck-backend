package com.shotcheck.domain.model

import java.time.Instant
import java.util.UUID

enum class UserRole {
    ADMIN,
    MEMBER
}

data class User(
    val id: UUID,
    val email: String,
    val passwordHash: String,
    val role: UserRole,
    val termsAccepted: Boolean,
    val verified: Boolean,
    val createdAt: Instant
)
