package com.shotcheck.infrastructure.adapter.out.persistence.entity

import jakarta.persistence.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(
    name = "events",
    indexes = [Index(name = "idx_events_owner_id", columnList = "owner_id")]
)
class EventEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID,

    @Column(name = "owner_id", nullable = false, updatable = false)
    var ownerId: UUID,

    @Column(name = "name", nullable = false, length = 120)
    var name: String,

    @Column(name = "event_date")
    var eventDate: LocalDate? = null,

    @Column(name = "event_time")
    var eventTime: LocalTime? = null,

    @Column(name = "equipment_type", length = 80)
    var equipmentType: String? = null,

    @Column(name = "notes", columnDefinition = "TEXT")
    var notes: String? = null,

    @OneToMany(mappedBy = "event", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("position ASC")
    var shotItems: MutableList<ShotItemEntity> = mutableListOf(),

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
)
