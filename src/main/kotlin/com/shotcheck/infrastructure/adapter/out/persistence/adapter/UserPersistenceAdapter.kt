package com.shotcheck.infrastructure.adapter.out.persistence.adapter

import com.shotcheck.domain.model.User
import com.shotcheck.domain.port.out.UserRepositoryPort
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toDomain
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toEntity
import com.shotcheck.infrastructure.adapter.out.persistence.repository.JpaUserRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class UserPersistenceAdapter(
    private val jpaUserRepository: JpaUserRepository
) : UserRepositoryPort {

    override fun findById(id: UUID): User? =
        jpaUserRepository.findById(id).orElse(null)?.toDomain()

    override fun findByEmail(email: String): User? =
        jpaUserRepository.findByEmailIgnoreCase(email.trim())?.toDomain()

    override fun existsByEmail(email: String): Boolean =
        jpaUserRepository.existsByEmailIgnoreCase(email.trim())

    override fun save(user: User): User =
        jpaUserRepository.save(user.toEntity()).toDomain()
}
