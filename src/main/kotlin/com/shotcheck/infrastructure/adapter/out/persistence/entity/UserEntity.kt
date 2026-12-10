package com.shotcheck.infrastructure.adapter.out.persistence.entity

import com.shotcheck.domain.model.UserRole
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "users",
    indexes = [Index(name = "idx_users_email", columnList = "email", unique = true)]
)
class UserEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID,

    @Column(name = "email", nullable = false, unique = true, length = 255)
    var email: String,

    @Column(name = "password_hash", nullable = false, length = 100)
    var passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    var role: UserRole,

    @Column(name = "terms_accepted", nullable = false)
    var termsAccepted: Boolean,

    @Column(name = "verified", nullable = false)
    var verified: Boolean,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant
)
