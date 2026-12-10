package com.shotcheck.domain.port.out

import com.shotcheck.domain.model.User
import java.util.UUID

interface UserRepositoryPort {
    fun findById(id: UUID): User?
    fun findByEmail(email: String): User?
    fun existsByEmail(email: String): Boolean
    fun save(user: User): User
}
