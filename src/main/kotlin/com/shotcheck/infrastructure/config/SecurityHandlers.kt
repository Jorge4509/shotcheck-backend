package com.shotcheck.infrastructure.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.shotcheck.infrastructure.adapter.`in`.web.dto.ErrorResponseDTO
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class RestAuthenticationEntryPoint(
    private val objectMapper: ObjectMapper
) : AuthenticationEntryPoint {

    private val log = LoggerFactory.getLogger(RestAuthenticationEntryPoint::class.java)

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: org.springframework.security.core.AuthenticationException
    ) {
        log.debug("Unauthorized request path={}", request.requestURI)
        write(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Authentication required", request.requestURI)
    }

    private fun write(response: HttpServletResponse, status: HttpStatus, code: String, message: String, path: String) {
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.writer.write(
            objectMapper.writeValueAsString(
                ErrorResponseDTO(status = status.value(), code = code, message = message, path = path)
            )
        )
    }
}

@Component
class RestAccessDeniedHandler(
    private val objectMapper: ObjectMapper
) : AccessDeniedHandler {

    private val log = LoggerFactory.getLogger(RestAccessDeniedHandler::class.java)

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        log.warn("Forbidden request path={}", request.requestURI)
        response.status = HttpStatus.FORBIDDEN.value()
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.writer.write(
            objectMapper.writeValueAsString(
                ErrorResponseDTO(
                    status = HttpStatus.FORBIDDEN.value(),
                    code = "FORBIDDEN",
                    message = "Access denied",
                    path = request.requestURI
                )
            )
        )
    }
}
