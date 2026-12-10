package com.shotcheck.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class ShotItemStatus {
    PENDING,
    IN_PROGRESS,
    DONE
}

data class ShotItem(
    val id: UUID,
    val name: String,
    val status: ShotItemStatus = ShotItemStatus.PENDING
)

data class Event(
    val id: UUID,
    val ownerId: UUID,
    val name: String,
    val eventDate: LocalDate?,
    val eventTime: LocalTime?,
    val equipmentType: String?,
    val notes: String?,
    val shotItems: List<ShotItem> = emptyList(),
    val createdAt: Instant,
    val updatedAt: Instant
) {
    val totalItems: Int get() = shotItems.size
    val completedItems: Int get() = shotItems.count { it.status == ShotItemStatus.DONE }
}
