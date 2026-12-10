package com.shotcheck.infrastructure.adapter.out.persistence.entity

import com.shotcheck.domain.model.EquipmentStatus
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(
    name = "equipment",
    indexes = [Index(name = "idx_equipment_owner_id", columnList = "owner_id")]
)
class EquipmentEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID,

    @Column(name = "owner_id", nullable = false, updatable = false)
    var ownerId: UUID,

    @Column(name = "name", nullable = false, length = 120)
    var name: String,

    @Column(name = "group_name", length = 120)
    var groupName: String? = null,

    @Column(name = "description", columnDefinition = "TEXT")
    var description: String? = null,

    @Column(name = "quantity")
    var quantity: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    var status: EquipmentStatus = EquipmentStatus.INCOMPLETE,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "equipment_images",
        joinColumns = [JoinColumn(name = "equipment_id")]
    )
    @Column(name = "image_url", length = 2048, nullable = false)
    @OrderColumn(name = "position")
    var imageUrls: MutableList<String> = mutableListOf(),

    @Column(name = "location_label", length = 200)
    var locationLabel: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
)
