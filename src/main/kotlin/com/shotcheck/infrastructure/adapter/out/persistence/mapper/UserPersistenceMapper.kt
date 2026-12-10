package com.shotcheck.infrastructure.adapter.out.persistence.mapper

import com.shotcheck.domain.model.User
import com.shotcheck.infrastructure.adapter.out.persistence.entity.UserEntity

fun UserEntity.toDomain(): User = User(
    id = id,
    email = email,
    passwordHash = passwordHash,
    role = role,
    termsAccepted = termsAccepted,
    verified = verified,
    createdAt = createdAt
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    email = email,
    passwordHash = passwordHash,
    role = role,
    termsAccepted = termsAccepted,
    verified = verified,
    createdAt = createdAt
)
