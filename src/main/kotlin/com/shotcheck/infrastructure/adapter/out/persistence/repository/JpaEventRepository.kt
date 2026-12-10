package com.shotcheck.infrastructure.adapter.out.persistence.repository

import com.shotcheck.infrastructure.adapter.out.persistence.entity.EventEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaEventRepository : JpaRepository<EventEntity, UUID> {
    fun findAllByOwnerIdOrderByCreatedAtDesc(ownerId: UUID): List<EventEntity>
}
