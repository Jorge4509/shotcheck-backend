package com.shotcheck.infrastructure.adapter.`in`.web.dto

import com.shotcheck.domain.model.EquipmentStatus
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class CreateEquipmentRequest(
    @field:NotBlank(message = "Equipment name is required")
    @field:Size(max = 120, message = "Equipment name must be at most 120 characters")
    val name: String,

    @field:Size(max = 120, message = "groupName must be at most 120 characters")
    val groupName: String? = null,

    @field:Size(max = 2000, message = "Description must be at most 2000 characters")
    val description: String? = null,

    @field:Min(value = 0, message = "quantity must be zero or positive")
    val quantity: Int? = null,

    val status: EquipmentStatus = EquipmentStatus.INCOMPLETE,

    val imageUrls: List<@Size(max = 2048, message = "imageUrl is too long") String> = emptyList(),

    @field:Size(max = 200, message = "locationLabel must be at most 200 characters")
    val locationLabel: String? = null
)

data class UpdateEquipmentRequest(
    @field:NotBlank(message = "Equipment name is required")
    @field:Size(max = 120, message = "Equipment name must be at most 120 characters")
    val name: String,

    @field:Size(max = 120, message = "groupName must be at most 120 characters")
    val groupName: String? = null,

    @field:Size(max = 2000, message = "Description must be at most 2000 characters")
    val description: String? = null,

    @field:Min(value = 0, message = "quantity must be zero or positive")
    val quantity: Int? = null,

    val status: EquipmentStatus = EquipmentStatus.INCOMPLETE,

    val imageUrls: List<@Size(max = 2048, message = "imageUrl is too long") String> = emptyList(),

    @field:Size(max = 200, message = "locationLabel must be at most 200 characters")
    val locationLabel: String? = null
)

data class EquipmentResponse(
    val id: UUID,
    val name: String,
    val groupName: String?,
    val description: String?,
    val quantity: Int?,
    val status: EquipmentStatus,
    val imageUrls: List<String>,
    val locationLabel: String?,
    val createdAt: Instant,
    val updatedAt: Instant
)
