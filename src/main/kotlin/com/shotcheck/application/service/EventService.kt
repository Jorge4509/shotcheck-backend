package com.shotcheck.application.service

import com.shotcheck.domain.exception.AccessDeniedException
import com.shotcheck.domain.exception.ResourceNotFoundException
import com.shotcheck.domain.model.Event
import com.shotcheck.domain.model.ShotItem
import com.shotcheck.domain.model.ShotItemStatus
import com.shotcheck.domain.port.`in`.*
import com.shotcheck.domain.port.out.EventRepositoryPort
import org.slf4j.LoggerFactory
import java.time.Instant
import java.util.UUID

class EventService(
    private val eventRepository: EventRepositoryPort
) : ListEventsUseCase, GetEventUseCase, CreateEventUseCase, UpdateEventUseCase, DeleteEventUseCase {

    private val log = LoggerFactory.getLogger(EventService::class.java)

    override fun listByOwner(ownerId: UUID): List<Event> = eventRepository.findAllByOwnerId(ownerId)

    override fun getById(eventId: UUID, ownerId: UUID): Event = findOwned(eventId, ownerId)

    override fun create(command: CreateEventCommand): Event {
        val now = Instant.now()
        val event = Event(
            id = UUID.randomUUID(),
            ownerId = command.ownerId,
            name = command.name.trim(),
            eventDate = command.eventDate,
            eventTime = command.eventTime,
            equipmentType = command.equipmentType?.trim()?.takeIf { it.isNotBlank() },
            notes = command.notes?.trim()?.takeIf { it.isNotBlank() },
            shotItems = command.shotItems.map { it.toDomain() },
            createdAt = now,
            updatedAt = now
        )
        val saved = eventRepository.save(event)
        log.info("Event created eventId={} ownerId={}", saved.id, ownerIdMasked(saved.ownerId))
        return saved
    }

    override fun update(command: UpdateEventCommand): Event {
        val existing = findOwned(command.eventId, command.ownerId)
        val updated = existing.copy(
            name = command.name.trim(),
            eventDate = command.eventDate,
            eventTime = command.eventTime,
            equipmentType = command.equipmentType?.trim()?.takeIf { it.isNotBlank() },
            notes = command.notes?.trim()?.takeIf { it.isNotBlank() },
            shotItems = command.shotItems.map { it.toDomain() },
            updatedAt = Instant.now()
        )
        val saved = eventRepository.save(updated)
        log.info("Event updated eventId={} ownerId={}", saved.id, ownerIdMasked(saved.ownerId))
        return saved
    }

    override fun delete(eventId: UUID, ownerId: UUID) {
        findOwned(eventId, ownerId)
        eventRepository.deleteById(eventId)
        log.info("Event deleted eventId={} ownerId={}", eventId, ownerIdMasked(ownerId))
    }

    private fun findOwned(eventId: UUID, ownerId: UUID): Event {
        val event = eventRepository.findById(eventId) ?: throw ResourceNotFoundException("Event")
        if (event.ownerId != ownerId) {
            // Hide existence of foreign resources
            throw AccessDeniedException("Access denied")
        }
        return event
    }

    private fun ShotItemCommand.toDomain(): ShotItem = ShotItem(
        id = this.id ?: UUID.randomUUID(),
        name = this.name.trim(),
        status = this.status?.let { runCatching { ShotItemStatus.valueOf(it) }.getOrDefault(ShotItemStatus.PENDING) }
            ?: ShotItemStatus.PENDING
    )

    private fun ownerIdMasked(ownerId: UUID): String = ownerId.toString().take(8) + "***"
}
