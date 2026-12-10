package com.shotcheck.infrastructure.adapter.`in`.web.mapper

import com.shotcheck.domain.model.Event
import com.shotcheck.domain.model.Equipment
import com.shotcheck.domain.model.ShotItem
import com.shotcheck.domain.port.`in`.AuthResult
import com.shotcheck.domain.port.`in`.RegisterResult
import com.shotcheck.domain.port.`in`.ShotItemCommand
import com.shotcheck.infrastructure.adapter.`in`.web.dto.*

fun RegisterResult.toResponse() = RegisterResponse(
    userId = userId,
    email = email,
    role = role,
    verified = verified
)

fun AuthResult.toResponse() = AuthResponse(
    accessToken = accessToken,
    tokenType = tokenType,
    expiresInSeconds = expiresInSeconds,
    userId = userId,
    email = email,
    role = role
)

fun ShotItemRequest.toCommand() = ShotItemCommand(
    id = id,
    name = name,
    status = status?.name
)

fun ShotItem.toResponse() = ShotItemResponse(
    id = id,
    name = name,
    status = status
)

fun Event.toResponse() = EventResponse(
    id = id,
    name = name,
    eventDate = eventDate,
    eventTime = eventTime,
    equipmentType = equipmentType,
    notes = notes,
    shotItems = shotItems.map { it.toResponse() },
    totalItems = totalItems,
    completedItems = completedItems,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Equipment.toResponse() = EquipmentResponse(
    id = id,
    name = name,
    groupName = groupName,
    description = description,
    quantity = quantity,
    status = status,
    imageUrls = imageUrls,
    locationLabel = locationLabel,
    createdAt = createdAt,
    updatedAt = updatedAt
)
