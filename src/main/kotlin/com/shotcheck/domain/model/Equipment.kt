package com.shotcheck.domain.model

import java.time.Instant
import java.util.UUID

enum class EquipmentStatus {
    INCOMPLETE,
    IN_PROGRESS,
    READY
}

data class Equipment(
    val id: UUID,
    val ownerId: UUID,
    val name: String,
    val groupName: String?,
    val description: String?,
    val quantity: Int?,
    val status: EquipmentStatus = EquipmentStatus.INCOMPLETE,
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String?,
    val createdAt: Instant,
    val updatedAt: Instant
)
