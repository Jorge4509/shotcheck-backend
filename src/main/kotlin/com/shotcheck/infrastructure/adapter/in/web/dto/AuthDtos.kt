package com.shotcheck.infrastructure.adapter.`in`.web.dto

import com.shotcheck.domain.model.UserRole
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.util.UUID

data class RegisterRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String,

    @field:NotBlank(message = "Password is required")
    @field:Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    val password: String,

    @field:NotNull(message = "Role is required")
    val role: UserRole,

    @field:NotNull(message = "termsAccepted is required")
    @field:AssertTrue(message = "Terms and conditions must be accepted")
    val termsAccepted: Boolean
)

data class LoginRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

data class VerifyOtpRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String,

    @field:NotBlank(message = "OTP code is required")
    @field:Size(min = 6, max = 6, message = "OTP code must be 6 digits")
    val code: String
)

data class RecoverPasswordRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String
)

data class ResendOtpRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String
)

data class ResetPasswordRequest(
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String,

    @field:NotBlank(message = "OTP code is required")
    @field:Size(min = 6, max = 6, message = "OTP code must be 6 digits")
    val code: String,

    @field:NotBlank(message = "New password is required")
    @field:Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    val newPassword: String
)

data class RegisterResponse(
    val userId: UUID,
    val email: String,
    val role: UserRole,
    val verified: Boolean
)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val userId: UUID,
    val email: String,
    val role: UserRole
)

data class MessageResponse(
    val message: String
)
