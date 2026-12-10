package com.shotcheck.infrastructure.config

import com.shotcheck.infrastructure.adapter.out.security.JwtTokenParser
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val tokenParser: JwtTokenParser
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(JwtAuthenticationFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val header = request.getHeader("Authorization")
        if (header != null && header.startsWith("Bearer ")) {
            val token = header.removePrefix("Bearer ").trim()
            if (token.isNotEmpty()) {
                try {
                    val claims = tokenParser.parse(token)
                    val userId = tokenParser.extractUserId(claims)
                    val role = tokenParser.extractRole(claims)
                    val authorities = if (role != null) listOf(SimpleGrantedAuthority("ROLE_$role")) else emptyList()
                    val auth = UsernamePasswordAuthenticationToken(userId, null, authorities)
                    SecurityContextHolder.getContext().authentication = auth
                } catch (ex: Exception) {
                    // Invalid token -> leave unauthenticated; entry point will handle 401 for protected routes.
                    log.debug("Invalid JWT on path={}", request.requestURI)
                    SecurityContextHolder.clearContext()
                }
            }
        }
        filterChain.doFilter(request, response)
    }
}
