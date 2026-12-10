package com.shotcheck.domain.port.`in`

import com.shotcheck.domain.model.UserRole
import java.util.UUID

data class RegisterCommand(
    val email: String,
    val password: String,
    val role: UserRole,
    val termsAccepted: Boolean
)

data class LoginCommand(
    val email: String,
    val password: String
)

data class VerifyOtpCommand(
    val email: String,
    val code: String
)

data class ResendOtpCommand(
    val email: String
)

data class RecoverPasswordRequestCommand(
    val email: String
)

data class ResetPasswordCommand(
    val email: String,
    val code: String,
    val newPassword: String
)

data class AuthResult(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val userId: UUID,
    val email: String,
    val role: UserRole
)

data class RegisterResult(
    val userId: UUID,
    val email: String,
    val role: UserRole,
    val verified: Boolean
)

interface RegisterUseCase {
    fun register(command: RegisterCommand): RegisterResult
}

interface LoginUseCase {
    fun login(command: LoginCommand): AuthResult
}

interface VerifyOtpUseCase {
    fun verifyOtp(command: VerifyOtpCommand): AuthResult
}

interface ResendOtpUseCase {
    fun resendOtp(command: ResendOtpCommand)
}

interface RecoverPasswordUseCase {
    fun requestRecovery(command: RecoverPasswordRequestCommand)
    fun resetPassword(command: ResetPasswordCommand)
}
