package com.shotcheck.domain.port.out

import com.shotcheck.domain.model.Equipment
import java.util.UUID

interface EquipmentRepositoryPort {
    fun findById(id: UUID): Equipment?
    fun findAllByOwnerId(ownerId: UUID): List<Equipment>
    fun save(equipment: Equipment): Equipment
    fun deleteById(id: UUID)
}
