package com.shotcheck.infrastructure.adapter.out.persistence.mapper

import com.shotcheck.domain.model.Equipment
import com.shotcheck.infrastructure.adapter.out.persistence.entity.EquipmentEntity

fun EquipmentEntity.toDomain(): Equipment = Equipment(
    id = id,
    ownerId = ownerId,
    name = name,
    groupName = groupName,
    description = description,
    quantity = quantity,
    status = status,
    imageUrls = imageUrls.toList(),
    locationLabel = locationLabel,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Equipment.toEntity(): EquipmentEntity = EquipmentEntity(
    id = id,
    ownerId = ownerId,
    name = name,
    groupName = groupName,
    description = description,
    quantity = quantity,
    status = status,
    imageUrls = imageUrls.toMutableList(),
    locationLabel = locationLabel,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun EquipmentEntity.applyDomain(equipment: Equipment) {
    name = equipment.name
    groupName = equipment.groupName
    description = equipment.description
    quantity = equipment.quantity
    status = equipment.status
    locationLabel = equipment.locationLabel
    updatedAt = equipment.updatedAt
    imageUrls.clear()
    imageUrls.addAll(equipment.imageUrls)
}
