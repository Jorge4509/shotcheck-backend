package com.shotcheck.infrastructure.config

import com.shotcheck.application.service.AuthService
import com.shotcheck.application.service.EquipmentService
import com.shotcheck.application.service.EventService
import com.shotcheck.domain.port.out.*
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

    @Bean
    fun authService(
        userRepository: UserRepositoryPort,
        passwordHasher: PasswordHasherPort,
        tokenProvider: TokenProviderPort,
        otpRepository: OtpRepositoryPort,
        notificationPort: NotificationPort,
        @Value("\${app.security.jwt.expiration-ms}") tokenExpirationMs: Long,
        @Value("\${app.security.otp.expiration-minutes}") otpExpirationMinutes: Long
    ) = AuthService(
        userRepository = userRepository,
        passwordHasher = passwordHasher,
        tokenProvider = tokenProvider,
        otpRepository = otpRepository,
        notificationPort = notificationPort,
        tokenExpirationMs = tokenExpirationMs,
        otpExpirationMinutes = otpExpirationMinutes
    )

    @Bean
    fun eventService(eventRepository: EventRepositoryPort) = EventService(eventRepository)

    @Bean
    fun equipmentService(
        equipmentRepository: EquipmentRepositoryPort,
        imageStoragePort: ImageStoragePort
    ) = EquipmentService(equipmentRepository, imageStoragePort)
}
