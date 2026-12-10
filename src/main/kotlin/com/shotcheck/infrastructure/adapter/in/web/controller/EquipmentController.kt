package com.shotcheck.infrastructure.adapter.`in`.web.controller

import com.shotcheck.domain.port.`in`.*
import com.shotcheck.infrastructure.adapter.`in`.web.dto.CreateEquipmentRequest
import com.shotcheck.infrastructure.adapter.`in`.web.dto.EquipmentResponse
import com.shotcheck.infrastructure.adapter.`in`.web.dto.UpdateEquipmentRequest
import com.shotcheck.infrastructure.adapter.`in`.web.mapper.toResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@RestController
@RequestMapping("/api/v1/equipment")
class EquipmentController(
    private val listEquipmentUseCase: ListEquipmentUseCase,
    private val getEquipmentUseCase: GetEquipmentUseCase,
    private val createEquipmentUseCase: CreateEquipmentUseCase,
    private val updateEquipmentUseCase: UpdateEquipmentUseCase,
    private val deleteEquipmentUseCase: DeleteEquipmentUseCase,
    private val addEquipmentImageUseCase: AddEquipmentImageUseCase
) {

    @GetMapping
    fun list(@AuthenticationPrincipal userId: UUID): ResponseEntity<List<EquipmentResponse>> {
        val items = listEquipmentUseCase.listByOwner(userId).map { it.toResponse() }
        return ResponseEntity.ok(items)
    }

    @GetMapping("/{equipmentId}")
    fun getById(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable equipmentId: UUID
    ): ResponseEntity<EquipmentResponse> {
        val item = getEquipmentUseCase.getById(equipmentId, userId)
        return ResponseEntity.ok(item.toResponse())
    }

    @PostMapping
    fun create(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: CreateEquipmentRequest
    ): ResponseEntity<EquipmentResponse> {
        val created = createEquipmentUseCase.create(
            CreateEquipmentCommand(
                ownerId = userId,
                name = request.name,
                groupName = request.groupName,
                description = request.description,
                quantity = request.quantity,
                status = request.status,
                imageUrls = request.imageUrls,
                locationLabel = request.locationLabel
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toResponse())
    }

    @PutMapping("/{equipmentId}")
    fun update(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable equipmentId: UUID,
        @Valid @RequestBody request: UpdateEquipmentRequest
    ): ResponseEntity<EquipmentResponse> {
        val updated = updateEquipmentUseCase.update(
            UpdateEquipmentCommand(
                equipmentId = equipmentId,
                ownerId = userId,
                name = request.name,
                groupName = request.groupName,
                description = request.description,
                quantity = request.quantity,
                status = request.status,
                imageUrls = request.imageUrls,
                locationLabel = request.locationLabel
            )
        )
        return ResponseEntity.ok(updated.toResponse())
    }

    @DeleteMapping("/{equipmentId}")
    fun delete(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable equipmentId: UUID
    ): ResponseEntity<Void> {
        deleteEquipmentUseCase.delete(equipmentId, userId)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{equipmentId}/image", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadImage(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable equipmentId: UUID,
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<EquipmentResponse> {
        if (file.isEmpty) {
            throw com.shotcheck.domain.exception.ValidationException("Image file is required")
        }
        val filename = file.originalFilename?.takeIf { it.isNotBlank() } ?: "equipment-image"
        val updated = addEquipmentImageUseCase.addImage(
            AddEquipmentImageCommand(
                equipmentId = equipmentId,
                ownerId = userId,
                filename = filename,
                bytes = file.bytes
            )
        )
        return ResponseEntity.ok(updated.toResponse())
    }
}

