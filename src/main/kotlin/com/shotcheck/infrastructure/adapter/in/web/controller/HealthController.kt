package com.shotcheck.infrastructure.adapter.`in`.web.controller

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController(
    private val jdbcTemplate: JdbcTemplate
) {
    private val log = LoggerFactory.getLogger(HealthController::class.java)

    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, String>> {
        val dbStatus = try {
            jdbcTemplate.queryForObject("SELECT 1", Int::class.java)
            "up"
        } catch (ex: Exception) {
            log.error("Health check: database is not reachable", ex)
            "down"
        }

        val body = linkedMapOf(
            "name" to "ShotCheck Backend",
            "description" to "API para la gestión de eventos y equipamiento técnico",
            "version" to "1.0.0",
            "status" to "running"
        )

        // Keep the response body contract stable; reflect DB failure in HTTP status.
        return if (dbStatus == "up") {
            ResponseEntity.ok(body)
        } else {
            ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body)
        }
    }
}
