package com.shotcheck.application.service

import com.shotcheck.domain.exception.AccessDeniedException
import com.shotcheck.domain.exception.ResourceNotFoundException
import com.shotcheck.domain.model.Equipment
import com.shotcheck.domain.port.`in`.*
import com.shotcheck.domain.port.out.EquipmentRepositoryPort
import com.shotcheck.domain.port.out.ImageStoragePort
import org.slf4j.LoggerFactory
import java.time.Instant
import java.util.UUID

class EquipmentService(
    private val equipmentRepository: EquipmentRepositoryPort,
    private val imageStoragePort: ImageStoragePort
) : ListEquipmentUseCase, GetEquipmentUseCase, CreateEquipmentUseCase, UpdateEquipmentUseCase, DeleteEquipmentUseCase, AddEquipmentImageUseCase {

    private val log = LoggerFactory.getLogger(EquipmentService::class.java)

    override fun listByOwner(ownerId: UUID): List<Equipment> = equipmentRepository.findAllByOwnerId(ownerId)

    override fun getById(equipmentId: UUID, ownerId: UUID): Equipment = findOwned(equipmentId, ownerId)

    override fun create(command: CreateEquipmentCommand): Equipment {
        val now = Instant.now()
        val equipment = Equipment(
            id = UUID.randomUUID(),
            ownerId = command.ownerId,
            name = command.name.trim(),
            groupName = command.groupName?.trim()?.takeIf { it.isNotBlank() },
            description = command.description?.trim()?.takeIf { it.isNotBlank() },
            quantity = command.quantity,
            status = command.status,
            imageUrls = command.imageUrls,
            locationLabel = command.locationLabel?.trim()?.takeIf { it.isNotBlank() },
            createdAt = now,
            updatedAt = now
        )
        val saved = equipmentRepository.save(equipment)
        log.info("Equipment created equipmentId={} ownerId={}", saved.id, mask(saved.ownerId))
        return saved
    }

    override fun update(command: UpdateEquipmentCommand): Equipment {
        val existing = findOwned(command.equipmentId, command.ownerId)
        val updated = existing.copy(
            name = command.name.trim(),
            groupName = command.groupName?.trim()?.takeIf { it.isNotBlank() },
            description = command.description?.trim()?.takeIf { it.isNotBlank() },
            quantity = command.quantity,
            status = command.status,
            imageUrls = command.imageUrls,
            locationLabel = command.locationLabel?.trim()?.takeIf { it.isNotBlank() },
            updatedAt = Instant.now()
        )
        val saved = equipmentRepository.save(updated)
        log.info("Equipment updated equipmentId={} ownerId={}", saved.id, mask(saved.ownerId))
        return saved
    }

    override fun delete(equipmentId: UUID, ownerId: UUID) {
        findOwned(equipmentId, ownerId)
        equipmentRepository.deleteById(equipmentId)
        log.info("Equipment deleted equipmentId={} ownerId={}", equipmentId, mask(ownerId))
    }

    override fun addImage(command: AddEquipmentImageCommand): Equipment {
        val existing = findOwned(command.equipmentId, command.ownerId)
        val folder = "shotcheck/equipment/${existing.id}"
        val secureUrl = imageStoragePort.upload(command.bytes, command.filename, folder)
        val updated = existing.copy(
            imageUrls = existing.imageUrls + secureUrl,
            updatedAt = Instant.now()
        )
        val saved = equipmentRepository.save(updated)
        log.info("Equipment image added equipmentId={} ownerId={}", saved.id, mask(saved.ownerId))
        return saved
    }

    private fun findOwned(equipmentId: UUID, ownerId: UUID): Equipment {
        val equipment = equipmentRepository.findById(equipmentId) ?: throw ResourceNotFoundException("Equipment")
        if (equipment.ownerId != ownerId) throw AccessDeniedException("Access denied")
        return equipment
    }

    private fun mask(ownerId: UUID): String = ownerId.toString().take(8) + "***"
}
