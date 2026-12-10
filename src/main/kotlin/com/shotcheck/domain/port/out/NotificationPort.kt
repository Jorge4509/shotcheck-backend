package com.shotcheck.domain.port.out

interface NotificationPort {
    fun sendPasswordRecovery(email: String, otpCode: String)
    fun sendVerificationOtp(email: String, otpCode: String)
}
