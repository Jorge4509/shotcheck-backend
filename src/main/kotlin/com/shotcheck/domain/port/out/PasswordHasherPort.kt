package com.shotcheck.domain.port.out

interface PasswordHasherPort {
    fun hash(rawPassword: String): String
    fun matches(rawPassword: String, hashedPassword: String): Boolean
}
