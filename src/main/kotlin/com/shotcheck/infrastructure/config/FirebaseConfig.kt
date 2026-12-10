package com.shotcheck.infrastructure.config

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import java.nio.file.Files
import java.nio.file.Path

@Configuration
class FirebaseConfig(
    @Value("\${firebase.credentials-path:}") private val credentialsPath: String
) {
    private val log = LoggerFactory.getLogger(FirebaseConfig::class.java)

    @PostConstruct
    fun initialize() {
        if (FirebaseApp.getApps().isNotEmpty()) {
            log.info("Firebase Admin already initialized")
            return
        }

        if (credentialsPath.isBlank()) {
            log.warn("Firebase credentials path is empty. Firebase Admin initialization skipped.")
            return
        }

        val path = resolvePath(credentialsPath)
        if (!Files.exists(path)) {
            log.warn("Firebase credentials file not found at '{}'. Firebase Admin initialization skipped.", credentialsPath)
            return
        }

        Files.newInputStream(path).use { input ->
            val options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(input))
                .build()
            FirebaseApp.initializeApp(options)
        }

        log.info("Firebase Admin initialized (credentialsPath={})", credentialsPath)
    }

    private fun resolvePath(configured: String): Path {
        val direct = Path.of(configured)
        if (Files.exists(direct)) return direct
        // Fallback: resolve relative to working directory
        return Path.of(System.getProperty("user.dir")).resolve(configured)
    }
}
