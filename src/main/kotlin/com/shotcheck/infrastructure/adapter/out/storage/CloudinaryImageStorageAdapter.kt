package com.shotcheck.infrastructure.adapter.out.storage

import com.cloudinary.Cloudinary
import com.shotcheck.domain.port.out.ImageStoragePort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class CloudinaryImageStorageAdapter(
    @Value("\${cloudinary.cloud-name}") private val cloudName: String,
    @Value("\${cloudinary.api-key}") private val apiKey: String,
    @Value("\${cloudinary.api-secret}") private val apiSecret: String
) : ImageStoragePort {

    private val log = LoggerFactory.getLogger(CloudinaryImageStorageAdapter::class.java)

    private val cloudinary: Cloudinary by lazy {
        require(cloudName.isNotBlank()) { "CLOUDINARY_CLOUD_NAME is not configured" }
        require(apiKey.isNotBlank()) { "CLOUDINARY_API_KEY is not configured" }
        require(apiSecret.isNotBlank()) { "CLOUDINARY_API_SECRET is not configured" }
        Cloudinary(
            mapOf(
                "cloud_name" to cloudName,
                "api_key" to apiKey,
                "api_secret" to apiSecret,
                "secure" to true
            )
        )
    }

    override fun upload(bytes: ByteArray, filename: String, folder: String?): String {
        val options = mutableMapOf<String, Any>(
            "resource_type" to "image",
            "use_filename" to true,
            "unique_filename" to true,
            "overwrite" to false
        )
        if (!folder.isNullOrBlank()) {
            options["folder"] = folder
        }

        val result = cloudinary.uploader().upload(bytes, options)
        val secureUrl = result["secure_url"] as? String
            ?: throw IllegalStateException("Cloudinary upload did not return secure_url")

        log.info("Image uploaded to Cloudinary folder={}", folder ?: "-")
        return secureUrl
    }
}
