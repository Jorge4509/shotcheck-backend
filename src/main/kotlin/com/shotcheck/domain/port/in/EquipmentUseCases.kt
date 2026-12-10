package com.shotcheck.domain.port.`in`

import com.shotcheck.domain.model.Equipment
import com.shotcheck.domain.model.EquipmentStatus
import java.util.UUID

data class CreateEquipmentCommand(
    val ownerId: UUID,
    val name: String,
    val groupName: String?,
    val description: String?,
    val quantity: Int?,
    val status: EquipmentStatus = EquipmentStatus.INCOMPLETE,
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String?
)

data class UpdateEquipmentCommand(
    val equipmentId: UUID,
    val ownerId: UUID,
    val name: String,
    val groupName: String?,
    val description: String?,
    val quantity: Int?,
    val status: EquipmentStatus,
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String?
)

data class AddEquipmentImageCommand(
    val equipmentId: UUID,
    val ownerId: UUID,
    val filename: String,
    val bytes: ByteArray
)

interface ListEquipmentUseCase {
    fun listByOwner(ownerId: UUID): List<Equipment>
}

interface GetEquipmentUseCase {
    fun getById(equipmentId: UUID, ownerId: UUID): Equipment
}

interface CreateEquipmentUseCase {
    fun create(command: CreateEquipmentCommand): Equipment
}

interface UpdateEquipmentUseCase {
    fun update(command: UpdateEquipmentCommand): Equipment
}

interface DeleteEquipmentUseCase {
    fun delete(equipmentId: UUID, ownerId: UUID)
}

interface AddEquipmentImageUseCase {
    fun addImage(command: AddEquipmentImageCommand): Equipment
}
