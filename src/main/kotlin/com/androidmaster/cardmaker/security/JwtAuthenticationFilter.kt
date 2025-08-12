package com.androidmaster.cardmaker.security

import com.androidmaster.cardmaker.service.CustomUserDetailsService
import com.androidmaster.cardmaker.util.JwtTokenUtil
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.MalformedJwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.security.SignatureException

@Component
class JwtAuthenticationFilter(
    private val jwtTokenUtil: JwtTokenUtil,
    private val userDetailsService: CustomUserDetailsService
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            val authHeader = request.getHeader("Authorization")
            println("Authorization Header: $authHeader") // Debug log

            val jwt = getJwtFromRequest(request)
            println("Extracted JWT: $jwt") // Debug log

            if (jwt != null) {
                println("Token validation result: ${jwtTokenUtil.validateToken(jwt)}") // Debug log

                if (jwtTokenUtil.validateToken(jwt)) {
                    val username = jwtTokenUtil.getUsernameFromToken(jwt)
                    println("Username from token: $username") // Debug log

                    val userDetails = userDetailsService.loadUserByUsername(username)
                    println("Loaded user details: $userDetails") // Debug log

                    val authentication = UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.authorities
                    )
                    authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
                    SecurityContextHolder.getContext().authentication = authentication
                }
            } else {
                println("No JWT token found in request") // Debug log
            }
        } catch (ex: Exception) {
            logger.error("Could not set user authentication in security context", ex)
            // Add more specific logging
            if (ex is SignatureException) {
                println("Invalid JWT signature")
            } else if (ex is MalformedJwtException) {
                println("Invalid JWT token")
            } else if (ex is ExpiredJwtException) {
                println("Expired JWT token")
            }
        }

        filterChain.doFilter(request, response)
    }

    private fun getJwtFromRequest(request: HttpServletRequest): String? {
        val bearerToken = request.getHeader("Authorization")
        return if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            bearerToken.substring(7)
        } else null
    }
}