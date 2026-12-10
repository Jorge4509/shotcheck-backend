package com.shotcheck.infrastructure.adapter.out.persistence.repository

import com.shotcheck.infrastructure.adapter.out.persistence.entity.EquipmentEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaEquipmentRepository : JpaRepository<EquipmentEntity, UUID> {
    fun findAllByOwnerIdOrderByCreatedAtDesc(ownerId: UUID): List<EquipmentEntity>
}
