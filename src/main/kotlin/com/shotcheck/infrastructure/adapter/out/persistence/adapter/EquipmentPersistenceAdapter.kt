package com.shotcheck.infrastructure.adapter.out.persistence.adapter

import com.shotcheck.domain.model.Equipment
import com.shotcheck.domain.port.out.EquipmentRepositoryPort
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.applyDomain
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toDomain
import com.shotcheck.infrastructure.adapter.out.persistence.mapper.toEntity
import com.shotcheck.infrastructure.adapter.out.persistence.repository.JpaEquipmentRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
class EquipmentPersistenceAdapter(
    private val jpaEquipmentRepository: JpaEquipmentRepository
) : EquipmentRepositoryPort {

    @Transactional(readOnly = true)
    override fun findById(id: UUID): Equipment? =
        jpaEquipmentRepository.findById(id).orElse(null)?.toDomain()

    @Transactional(readOnly = true)
    override fun findAllByOwnerId(ownerId: UUID): List<Equipment> =
        jpaEquipmentRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).map { it.toDomain() }

    @Transactional
    override fun save(equipment: Equipment): Equipment {
        val existing = jpaEquipmentRepository.findById(equipment.id).orElse(null)
        val entity = if (existing == null) {
            equipment.toEntity()
        } else {
            existing.applyDomain(equipment)
            existing
        }
        return jpaEquipmentRepository.save(entity).toDomain()
    }

    @Transactional
    override fun deleteById(id: UUID) {
        jpaEquipmentRepository.deleteById(id)
    }
}
