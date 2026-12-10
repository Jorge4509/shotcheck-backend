package com.shotcheck.domain.port.out

interface ImageStoragePort {
    /**
     * Uploads an image and returns its secure URL.
     */
    fun upload(bytes: ByteArray, filename: String, folder: String? = null): String
}
