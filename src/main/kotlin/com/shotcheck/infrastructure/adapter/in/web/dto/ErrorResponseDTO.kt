package com.shotcheck.infrastructure.adapter.`in`.web.dto

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.Instant

@JsonInclude(JsonInclude.Include.NON_NULL)
data class ErrorResponseDTO(
    val timestamp: Instant = Instant.now(),
    val status: Int,
    val code: String,
    val message: String,
    val path: String,
    val details: List<FieldErrorDTO>? = null
)

data class FieldErrorDTO(
    val field: String,
    val message: String
)
