package com.shotcheck.infrastructure.adapter.out.persistence.adapter

import com.shotcheck.domain.model.Event
import com.shotcheck.domain.port.out.EventRepositoryPort
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.applyDomain
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toDomain
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toEntity
import com.shotcheck.infrastructure.adapter.out.persistence.repository.JpaEventRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
class EventPersistenceAdapter(
    private val jpaEventRepository: JpaEventRepository
) : EventRepositoryPort {

    @Transactional(readOnly = true)
    override fun findById(id: UUID): Event? =
        jpaEventRepository.findById(id).orElse(null)?.toDomain()

    @Transactional(readOnly = true)
    override fun findAllByOwnerId(ownerId: UUID): List<Event> =
        jpaEventRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).map { it.toDomain() }

    @Transactional
    override fun save(event: Event): Event {
        val existing = jpaEventRepository.findById(event.id).orElse(null)
        val entity = if (existing == null) {
            event.toEntity()
        } else {
            existing.applyDomain(event)
            existing
        }
        return jpaEventRepository.save(entity).toDomain()
    }

    @Transactional
    override fun deleteById(id: UUID) {
        jpaEventRepository.deleteById(id)
    }
}
