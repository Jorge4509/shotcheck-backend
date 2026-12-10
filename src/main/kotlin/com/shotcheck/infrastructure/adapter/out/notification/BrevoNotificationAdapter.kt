package com.shotcheck.infrastructure.adapter.out.notification

import com.fasterxml.jackson.databind.ObjectMapper
import com.shotcheck.domain.port.out.NotificationPort
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class BrevoNotificationAdapter(
    private val objectMapper: ObjectMapper,
    @Value("\${brevo.api-key}") private val apiKey: String,
    @Value("\${brevo.sender-email}") private val senderEmail: String,
    @Value("\${brevo.sender-name}") private val senderName: String,
    @Value("\${brevo.api-url}") private val apiUrl: String
) : NotificationPort {

    private val log = LoggerFactory.getLogger(BrevoNotificationAdapter::class.java)
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(Duration.ofSeconds(15))
        .connectTimeout(Duration.ofSeconds(10))
        .build()

    override fun sendPasswordRecovery(email: String, otpCode: String) {
        sendOtp(
            toEmail = email,
            subject = "ShotCheck - Recuperación de contraseña",
            purpose = "password recovery",
            otpCode = otpCode
        )
    }

    override fun sendVerificationOtp(email: String, otpCode: String) {
        sendOtp(
            toEmail = email,
            subject = "ShotCheck - Código de verificación",
            purpose = "account verification",
            otpCode = otpCode
        )
    }

    private fun sendOtp(toEmail: String, subject: String, purpose: String, otpCode: String) {
        val normalizedEmail = toEmail.trim().lowercase()
        require(apiKey.isNotBlank()) { "BREVO_API_KEY is not configured" }
        require(senderEmail.isNotBlank()) { "BREVO_SENDER_EMAIL is not configured" }

        val payload = mapOf(
            "sender" to mapOf(
                "name" to senderName,
                "email" to senderEmail
            ),
            "to" to listOf(mapOf("email" to normalizedEmail)),
            "subject" to subject,
            "htmlContent" to buildHtmlContent(purpose, otpCode),
            "textContent" to buildTextContent(purpose, otpCode)
        )

        val body = objectMapper.writeValueAsString(payload)
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(apiUrl)
            .post(body)
            .addHeader("accept", "application/json")
            .addHeader("content-type", "application/json")
            .addHeader("api-key", apiKey)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val responseBody = response.body?.string()?.take(500)
                log.error("Brevo email send failed purpose={} emailHash={} status={}", purpose, normalizedEmail.hashCode(), response.code)
                throw IllegalStateException("Brevo API error: HTTP ${response.code}")
            }
            log.info("Brevo email sent purpose={} emailHash={} status={}", purpose, normalizedEmail.hashCode(), response.code)
        }
    }

    private fun buildHtmlContent(purpose: String, otpCode: String): String =
        """
        <html>
          <body style="font-family: Arial, sans-serif; color: #111;">
            <h2>ShotCheck</h2>
            <p>Tu código de $purpose es:</p>
            <p style="font-size: 28px; font-weight: bold; letter-spacing: 4px;">$otpCode</p>
            <p>Este código expira pronto. Si no solicitaste esto, ignora este mensaje.</p>
          </body>
        </html>
        """.trimIndent()

    private fun buildTextContent(purpose: String, otpCode: String): String =
        "ShotCheck - Tu código de $purpose es: $otpCode. Este código expira pronto."
}
