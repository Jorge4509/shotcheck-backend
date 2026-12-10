package com.shotcheck.infrastructure.adapter.`in`.web.controller

import com.shotcheck.domain.port.`in`.*
import com.shotcheck.infrastructure.adapter.`in`.web.dto.CreateEventRequest
import com.shotcheck.infrastructure.adapter.`in`.web.dto.EventResponse
import com.shotcheck.infrastructure.adapter.`in`.web.dto.UpdateEventRequest
import com.shotcheck.infrastructure.adapter.`in`.web.mapper.toCommand
import com.shotcheck.infrastructure.adapter.`in`.web.mapper.toResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/events")
class EventController(
    private val listEventsUseCase: ListEventsUseCase,
    private val getEventUseCase: GetEventUseCase,
    private val createEventUseCase: CreateEventUseCase,
    private val updateEventUseCase: UpdateEventUseCase,
    private val deleteEventUseCase: DeleteEventUseCase
) {

    @GetMapping
    fun list(@AuthenticationPrincipal userId: UUID): ResponseEntity<List<EventResponse>> {
        val events = listEventsUseCase.listByOwner(userId).map { it.toResponse() }
        return ResponseEntity.ok(events)
    }

    @GetMapping("/{eventId}")
    fun getById(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable eventId: UUID
    ): ResponseEntity<EventResponse> {
        val event = getEventUseCase.getById(eventId, userId)
        return ResponseEntity.ok(event.toResponse())
    }

    @PostMapping
    fun create(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: CreateEventRequest
    ): ResponseEntity<EventResponse> {
        val created = createEventUseCase.create(
            CreateEventCommand(
                ownerId = userId,
                name = request.name,
                eventDate = request.eventDate,
                eventTime = request.eventTime,
                equipmentType = request.equipmentType,
                notes = request.notes,
                shotItems = request.shotItems.map { it.toCommand() }
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toResponse())
    }

    @PutMapping("/{eventId}")
    fun update(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable eventId: UUID,
        @Valid @RequestBody request: UpdateEventRequest
    ): ResponseEntity<EventResponse> {
        val updated = updateEventUseCase.update(
            UpdateEventCommand(
                eventId = eventId,
                ownerId = userId,
                name = request.name,
                eventDate = request.eventDate,
                eventTime = request.eventTime,
                equipmentType = request.equipmentType,
                notes = request.notes,
                shotItems = request.shotItems.map { it.toCommand() }
            )
        )
        return ResponseEntity.ok(updated.toResponse())
    }

    @DeleteMapping("/{eventId}")
    fun delete(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable eventId: UUID
    ): ResponseEntity<Void> {
        deleteEventUseCase.delete(eventId, userId)
        return ResponseEntity.noContent().build()
    }
}
