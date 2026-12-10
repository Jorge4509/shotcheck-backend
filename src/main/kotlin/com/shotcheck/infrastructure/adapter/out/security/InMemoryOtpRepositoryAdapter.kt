package com.shotcheck.infrastructure.adapter.out.security

import com.shotcheck.domain.port.out.OtpRecord
import com.shotcheck.domain.port.out.OtpRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Component
class InMemoryOtpRepositoryAdapter : OtpRepositoryPort {

    private val log = LoggerFactory.getLogger(InMemoryOtpRepositoryAdapter::class.java)
    private val store = ConcurrentHashMap<String, OtpRecord>()

    override fun save(email: String, code: String, expiresAt: Instant) {
        val key = normalize(email)
        store[key] = OtpRecord(email = key, code = code, expiresAt = expiresAt)
        log.info("OTP stored emailHash={}", key.hashCode())
    }

    override fun find(email: String): OtpRecord? {
        val key = normalize(email)
        val record = store[key] ?: return null
        if (Instant.now().isAfter(record.expiresAt)) {
            store.remove(key)
            log.info("OTP expired emailHash={}", key.hashCode())
            return null
        }
        return record
    }

    override fun delete(email: String) {
        store.remove(normalize(email))
    }

    private fun normalize(email: String): String = email.trim().lowercase()
}
