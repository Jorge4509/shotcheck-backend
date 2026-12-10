package com.shotcheck.application.service

import com.shotcheck.domain.exception.ConflictException
import com.shotcheck.domain.exception.InvalidCredentialsException
import com.shotcheck.domain.exception.ResourceNotFoundException
import com.shotcheck.domain.exception.ValidationException
import com.shotcheck.domain.model.User
import com.shotcheck.domain.port.`in`.*
import com.shotcheck.domain.port.out.*
import org.slf4j.LoggerFactory
import java.security.SecureRandom
import java.time.Instant
import java.util.UUID

class AuthService(
    private val userRepository: UserRepositoryPort,
    private val passwordHasher: PasswordHasherPort,
    private val tokenProvider: TokenProviderPort,
    private val otpRepository: OtpRepositoryPort,
    private val notificationPort: NotificationPort,
    private val tokenExpirationMs: Long,
    private val otpExpirationMinutes: Long
) : RegisterUseCase, LoginUseCase, VerifyOtpUseCase, ResendOtpUseCase, RecoverPasswordUseCase {

    private val log = LoggerFactory.getLogger(AuthService::class.java)
    private val random = SecureRandom()

    override fun register(command: RegisterCommand): RegisterResult {
        val normalizedEmail = command.email.trim().lowercase()
        // Defensive business validation (controller validates too) -> 400, not 500.
        if (!command.termsAccepted) {
            throw ValidationException("Terms and conditions must be accepted")
        }
        if (command.password.length < 8) {
            throw ValidationException("Password must be at least 8 characters")
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            log.warn("Registration conflict for emailHash={}", normalizedEmail.hashCode())
            throw ConflictException("Email is already registered")
        }

        val user = User(
            id = UUID.randomUUID(),
            email = normalizedEmail,
            passwordHash = passwordHasher.hash(command.password),
            role = command.role,
            termsAccepted = true,
            verified = false,
            createdAt = Instant.now()
        )
        val saved = userRepository.save(user)

        val otp = generateOtpCode()
        otpRepository.save(normalizedEmail, otp, Instant.now().plusSeconds(otpExpirationMinutes * 60))
        notificationPort.sendVerificationOtp(saved.email, otp)
        log.info("User registered userId={}", saved.id)

        return RegisterResult(
            userId = saved.id,
            email = saved.email,
            role = saved.role,
            verified = saved.verified
        )
    }

    override fun login(command: LoginCommand): AuthResult {
        val normalizedEmail = command.email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw InvalidCredentialsException()

        if (!passwordHasher.matches(command.password, user.passwordHash)) {
            log.warn("Failed login attempt userId={}", user.id)
            throw InvalidCredentialsException()
        }

        return issueToken(user)
    }

    override fun verifyOtp(command: VerifyOtpCommand): AuthResult {
        val normalizedEmail = command.email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw ResourceNotFoundException("User")

        val record = otpRepository.find(normalizedEmail)
            ?: throw ValidationException("Invalid or expired OTP code")

        if (record.code != command.code.trim()) {
            throw ValidationException("Invalid or expired OTP code")
        }

        otpRepository.delete(normalizedEmail)

        val verifiedUser = if (!user.verified) {
            userRepository.save(user.copy(verified = true))
        } else {
            user
        }

        log.info("OTP verified userId={}", verifiedUser.id)
        return issueToken(verifiedUser)
    }

    override fun resendOtp(command: ResendOtpCommand) {
        val normalizedEmail = command.email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw ResourceNotFoundException("User")

        val otp = generateOtpCode()
        otpRepository.save(normalizedEmail, otp, Instant.now().plusSeconds(otpExpirationMinutes * 60))
        notificationPort.sendVerificationOtp(user.email, otp)
        log.info("OTP resent userId={}", user.id)
    }

    override fun requestRecovery(command: RecoverPasswordRequestCommand) {
        val normalizedEmail = command.email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
        // Do not reveal whether email exists; still act silently.
        if (user == null) {
            log.info("Password recovery requested for unknown emailHash={}", normalizedEmail.hashCode())
            return
        }
        val otp = generateOtpCode()
        otpRepository.save(normalizedEmail, otp, Instant.now().plusSeconds(otpExpirationMinutes * 60))
        notificationPort.sendPasswordRecovery(normalizedEmail, otp)
        log.info("Password recovery OTP issued userId={}", user.id)
    }

    override fun resetPassword(command: ResetPasswordCommand) {
        val normalizedEmail = command.email.trim().lowercase()
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw ResourceNotFoundException("User")

        val record = otpRepository.find(normalizedEmail)
            ?: throw ValidationException("Invalid or expired OTP code")
        if (record.code != command.code.trim()) {
            throw ValidationException("Invalid or expired OTP code")
        }
        if (command.newPassword.length < 8) {
            throw ValidationException("Password must be at least 8 characters")
        }

        otpRepository.delete(normalizedEmail)

        val updated = user.copy(passwordHash = passwordHasher.hash(command.newPassword))
        userRepository.save(updated)
        log.info("Password reset completed userId={}", user.id)
    }

    private fun issueToken(user: User): AuthResult {
        val token = tokenProvider.generate(
            TokenClaims(userId = user.id, email = user.email, role = user.role.name)
        )
        return AuthResult(
            accessToken = token,
            expiresInSeconds = tokenExpirationMs / 1000,
            userId = user.id,
            email = user.email,
            role = user.role
        )
    }

    private fun generateOtpCode(): String = (100000 + random.nextInt(900000)).toString()
}
