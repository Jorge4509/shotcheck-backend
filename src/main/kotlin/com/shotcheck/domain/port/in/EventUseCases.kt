package com.shotcheck.domain.port.`in`

import com.shotcheck.domain.model.Event
import com.shotcheck.domain.model.ShotItem
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class ShotItemCommand(
    val id: UUID? = null,
    val name: String,
    val status: String? = null
)

data class CreateEventCommand(
    val ownerId: UUID,
    val name: String,
    val eventDate: LocalDate?,
    val eventTime: LocalTime?,
    val equipmentType: String?,
    val notes: String?,
    val shotItems: List<ShotItemCommand> = emptyList()
)

data class UpdateEventCommand(
    val eventId: UUID,
    val ownerId: UUID,
    val name: String,
    val eventDate: LocalDate?,
    val eventTime: LocalTime?,
    val equipmentType: String?,
    val notes: String?,
    val shotItems: List<ShotItemCommand> = emptyList()
)

interface ListEventsUseCase {
    fun listByOwner(ownerId: UUID): List<Event>
}

interface GetEventUseCase {
    fun getById(eventId: UUID, ownerId: UUID): Event
}

interface CreateEventUseCase {
    fun create(command: CreateEventCommand): Event
}

interface UpdateEventUseCase {
    fun update(command: UpdateEventCommand): Event
}

interface DeleteEventUseCase {
    fun delete(eventId: UUID, ownerId: UUID)
}
