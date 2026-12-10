package com.shotcheck.infrastructure.adapter.out.persistence.mapper

import com.shotcheck.domain.model.Event
import com.shotcheck.domain.model.ShotItem
import com.shotcheck.infrastructure.adapter.out.persistence.entity.EventEntity
import com.shotcheck.infrastructure.adapter.out.persistence.entity.ShotItemEntity

fun ShotItemEntity.toDomain(): ShotItem = ShotItem(
    id = id,
    name = name,
    status = status
)

fun ShotItem.toEntity(event: EventEntity, position: Int): ShotItemEntity = ShotItemEntity(
    id = id,
    event = event,
    name = name,
    status = status,
    position = position
)

fun EventEntity.toDomain(): Event = Event(
    id = id,
    ownerId = ownerId,
    name = name,
    eventDate = eventDate,
    eventTime = eventTime,
    equipmentType = equipmentType,
    notes = notes,
    shotItems = shotItems.sortedBy { it.position }.map { it.toDomain() },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Event.toEntity(): EventEntity {
    val entity = EventEntity(
        id = id,
        ownerId = ownerId,
        name = name,
        eventDate = eventDate,
        eventTime = eventTime,
        equipmentType = equipmentType,
        notes = notes,
        shotItems = mutableListOf(),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
    val items = shotItems.mapIndexed { index, item -> item.toEntity(entity, index) }.toMutableList()
    entity.shotItems = items
    return entity
}

fun EventEntity.applyDomain(event: Event) {
    name = event.name
    eventDate = event.eventDate
    eventTime = event.eventTime
    equipmentType = event.equipmentType
    notes = event.notes
    updatedAt = event.updatedAt
    // Replace shot items (orphanRemoval handles deletes)
    shotItems.clear()
    shotItems.addAll(event.shotItems.mapIndexed { index, item -> item.toEntity(this, index) })
}
