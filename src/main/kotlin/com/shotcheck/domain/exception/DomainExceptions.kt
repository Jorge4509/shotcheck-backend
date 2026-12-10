package com.shotcheck.domain.exception

sealed class DomainException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)

class ValidationException(message: String) : DomainException(message)

class InvalidCredentialsException(
    message: String = "Invalid email or password"
) : DomainException(message)

class AccessDeniedException(
    message: String = "Access denied"
) : DomainException(message)

class ResourceNotFoundException(resource: String, id: String? = null) : DomainException(
    if (id == null) "$resource not found" else "$resource not found"
)

class ConflictException(message: String) : DomainException(message)
