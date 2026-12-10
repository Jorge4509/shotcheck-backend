package com.shotcheck.infrastructure.adapter.`in`.web.advice

import com.shotcheck.domain.exception.AccessDeniedException
import com.shotcheck.domain.exception.ConflictException
import com.shotcheck.domain.exception.DomainException
import com.shotcheck.domain.exception.InvalidCredentialsException
import com.shotcheck.domain.exception.ResourceNotFoundException
import com.shotcheck.domain.exception.ValidationException
import com.shotcheck.infrastructure.adapter.`in`.web.dto.ErrorResponseDTO
import com.shotcheck.infrastructure.adapter.`in`.web.dto.FieldErrorDTO
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authorization.AuthorizationDeniedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponseDTO> {
        val details = ex.bindingResult.fieldErrors.map {
            FieldErrorDTO(field = it.field, message = it.defaultMessage ?: "Invalid value")
        }
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", request.requestURI, details)
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponseDTO> {
        val details = ex.constraintViolations.map {
            FieldErrorDTO(field = it.propertyPath.toString(), message = it.message)
        }
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", request.requestURI, details)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class, MissingServletRequestParameterException::class, MethodArgumentTypeMismatchException::class, MissingServletRequestPartException::class)
    fun handleBadRequest(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> {
        log.debug("Bad request on {}: {}", request.requestURI, ex.message)
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Malformed or missing request data", request.requestURI)
    }

    @ExceptionHandler(ValidationException::class)
    fun handleDomainValidation(ex: ValidationException, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> =
        build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", ex.message ?: "Validation failed", request.requestURI)

    @ExceptionHandler(InvalidCredentialsException::class, BadCredentialsException::class)
    fun handleInvalidCredentials(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> =
        build(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Invalid credentials", request.requestURI)

    @ExceptionHandler(AccessDeniedException::class, AuthorizationDeniedException::class)
    fun handleAccessDenied(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> {
        log.warn("Access denied path={}", request.requestURI)
        return build(HttpStatus.FORBIDDEN, "FORBIDDEN", "Access denied", request.requestURI)
    }

    @ExceptionHandler(ResourceNotFoundException::class, NoResourceFoundException::class)
    fun handleNotFound(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> {
        val message = if (ex is ResourceNotFoundException) ex.message ?: "Resource not found" else "Resource not found"
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND", message, request.requestURI)
    }

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> =
        build(HttpStatus.CONFLICT, "CONFLICT", ex.message ?: "Conflict", request.requestURI)

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleMaxUploadSize(ex: MaxUploadSizeExceededException, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> =
        build(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Uploaded file is too large", request.requestURI)

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotSupported(
        ex: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponseDTO> =
        build(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "HTTP method not supported", request.requestURI)

    @ExceptionHandler(DomainException::class)
    fun handleDomain(ex: DomainException, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> {
        // Fallback for any unmapped domain exception: treat as bad request to avoid leaking 500s.
        log.warn("Unhandled domain exception type={} path={}", ex::class.simpleName, request.requestURI)
        return build(HttpStatus.BAD_REQUEST, "DOMAIN_ERROR", ex.message ?: "Request could not be processed", request.requestURI)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponseDTO> {
        // Never leak stack traces or internal details. Log with correlation-friendly path only.
        log.error("Unexpected error path={} type={}", request.requestURI, ex::class.simpleName, ex)
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected error. Please try again later.", request.requestURI)
    }

    private fun build(
        status: HttpStatus,
        code: String,
        message: String,
        path: String,
        details: List<FieldErrorDTO>? = null
    ): ResponseEntity<ErrorResponseDTO> =
        ResponseEntity.status(status).body(
            ErrorResponseDTO(
                status = status.value(),
                code = code,
                message = message,
                path = path,
                details = details?.takeIf { it.isNotEmpty() }
            )
        )
}
