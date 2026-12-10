package com.shotcheck.domain.port.out

import com.shotcheck.domain.model.Event
import java.util.UUID

interface EventRepositoryPort {
    fun findById(id: UUID): Event?
    fun findAllByOwnerId(ownerId: UUID): List<Event>
    fun save(event: Event): Event
    fun deleteById(id: UUID)
}
