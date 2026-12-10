package com.shotcheck.infrastructure.adapter.out.persistence.entity

import com.shotcheck.domain.model.ShotItemStatus
import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(
    name = "shot_items",
    indexes = [Index(name = "idx_shot_items_event_id", columnList = "event_id")]
)
class ShotItemEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    var event: EventEntity? = null,

    @Column(name = "name", nullable = false, length = 120)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    var status: ShotItemStatus = ShotItemStatus.PENDING,

    @Column(name = "position", nullable = false)
    var position: Int = 0
)
