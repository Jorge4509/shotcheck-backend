package com.shotcheck

import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.core.env.Environment

@SpringBootApplication
class ShotCheckBackendApplication {

    private val log = LoggerFactory.getLogger(ShotCheckBackendApplication::class.java)

    @Bean
    fun startupMessage(environment: Environment) = ApplicationRunner { _: ApplicationArguments ->
        val port = environment.getProperty("local.server.port")
            ?: environment.getProperty("server.port", "8080")
        val healthUrl = "http://localhost:$port/health"

        log.info("ShotCheck Backend is running")
        log.info("Health Check: {}", healthUrl)
    }
}

fun main(args: Array<String>) {
    runApplication<ShotCheckBackendApplication>(*args)
}
