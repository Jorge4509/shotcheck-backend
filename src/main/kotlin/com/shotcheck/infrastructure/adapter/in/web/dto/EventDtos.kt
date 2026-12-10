package com.shotcheck.infrastructure.adapter.`in`.web.dto

import com.shotcheck.domain.model.ShotItemStatus
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class ShotItemRequest(
    val id: UUID? = null,

    @field:NotBlank(message = "Shot item name is required")
    @field:Size(max = 120, message = "Shot item name must be at most 120 characters")
    val name: String,

    val status: ShotItemStatus? = ShotItemStatus.PENDING
)

data class ShotItemResponse(
    val id: UUID,
    val name: String,
    val status: ShotItemStatus
)

data class CreateEventRequest(
    @field:NotBlank(message = "Event name is required")
    @field:Size(max = 120, message = "Event name must be at most 120 characters")
    val name: String,

    val eventDate: LocalDate? = null,
    val eventTime: LocalTime? = null,

    @field:Size(max = 80, message = "equipmentType must be at most 80 characters")
    val equipmentType: String? = null,

    @field:Size(max = 2000, message = "Notes must be at most 2000 characters")
    val notes: String? = null,

    @field:Valid
    val shotItems: List<ShotItemRequest> = emptyList()
)

data class UpdateEventRequest(
    @field:NotBlank(message = "Event name is required")
    @field:Size(max = 120, message = "Event name must be at most 120 characters")
    val name: String,

    val eventDate: LocalDate? = null,
    val eventTime: LocalTime? = null,

    @field:Size(max = 80, message = "equipmentType must be at most 80 characters")
    val equipmentType: String? = null,

    @field:Size(max = 2000, message = "Notes must be at most 2000 characters")
    val notes: String? = null,

    @field:Valid
    val shotItems: List<ShotItemRequest> = emptyList()
)

data class EventResponse(
    val id: UUID,
    val name: String,
    val eventDate: LocalDate?,
    val eventTime: LocalTime?,
    val equipmentType: String?,
    val notes: String?,
    val shotItems: List<ShotItemResponse>,
    val totalItems: Int,
    val completedItems: Int,
    val createdAt: Instant,
    val updatedAt: Instant
)
