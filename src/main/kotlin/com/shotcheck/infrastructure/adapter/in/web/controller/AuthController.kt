package com.shotcheck.infrastructure.adapter.`in`.web.controller

import com.shotcheck.domain.port.`in`.*
import com.shotcheck.infrastructure.adapter.`in`.web.dto.*
import com.shotcheck.infrastructure.adapter.`in`.web.mapper.toResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val resendOtpUseCase: ResendOtpUseCase,
    private val recoverPasswordUseCase: RecoverPasswordUseCase
) {

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<RegisterResponse> {
        val result = registerUseCase.register(
            RegisterCommand(
                email = request.email,
                password = request.password,
                role = request.role,
                termsAccepted = request.termsAccepted
            )
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(result.toResponse())
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthResponse> {
        val result = loginUseCase.login(
            LoginCommand(email = request.email, password = request.password)
        )
        return ResponseEntity.ok(result.toResponse())
    }

    @PostMapping("/verify-otp")
    fun verifyOtp(@Valid @RequestBody request: VerifyOtpRequest): ResponseEntity<AuthResponse> {
        val result = verifyOtpUseCase.verifyOtp(
            VerifyOtpCommand(email = request.email, code = request.code)
        )
        return ResponseEntity.ok(result.toResponse())
    }

    @PostMapping("/resend-otp")
    fun resendOtp(@Valid @RequestBody request: ResendOtpRequest): ResponseEntity<MessageResponse> {
        resendOtpUseCase.resendOtp(ResendOtpCommand(email = request.email))
        return ResponseEntity.ok(MessageResponse("OTP sent successfully"))
    }

    @PostMapping("/recover-password")
    fun recoverPassword(@Valid @RequestBody request: RecoverPasswordRequest): ResponseEntity<MessageResponse> {
        recoverPasswordUseCase.requestRecovery(RecoverPasswordRequestCommand(email = request.email))
        // Generic response to avoid account enumeration.
        return ResponseEntity.ok(MessageResponse("If the email exists, a recovery code has been sent"))
    }

    @PostMapping("/reset-password")
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest): ResponseEntity<MessageResponse> {
        recoverPasswordUseCase.resetPassword(
            ResetPasswordCommand(
                email = request.email,
                code = request.code,
                newPassword = request.newPassword
            )
        )
        return ResponseEntity.ok(MessageResponse("Password updated successfully"))
    }
}
