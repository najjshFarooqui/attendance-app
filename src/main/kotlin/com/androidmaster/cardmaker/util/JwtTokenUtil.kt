package com.androidmaster.cardmaker.util

import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey



@Component
class JwtTokenUtil {
    // Hardcoded values
    private val secret = "ogFmKoi28vnZOFd7kQqZHKbWvkeQdPlu" // Your same secret
    private val jwtExpirationMs = 86400000L // 24 hours in ms

    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    // Rest of your existing implementation...
    fun generateToken(userDetails: UserDetails): String {
        return Jwts.builder()
            .setSubject(userDetails.username)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(key)
            .compact()
    }

    fun getUsernameFromToken(token: String): String {
        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .body
            .subject
    }

    // Basic token validation (structure and expiration)
    fun validateToken(token: String): Boolean {
        return try {
            val claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
            println("Token expires at: ${claims.body.expiration}") // Debug log
            true
        } catch (ex: SignatureException) {
            logger.error("Invalid JWT signature: ${ex.message}")
            false
        } catch (ex: MalformedJwtException) {
            logger.error("Invalid JWT token: ${ex.message}")
            false
        } catch (ex: ExpiredJwtException) {
            logger.error("Expired JWT token: ${ex.message}")
            false
        } catch (ex: UnsupportedJwtException) {
            logger.error("Unsupported JWT token: ${ex.message}")
            false
        } catch (ex: IllegalArgumentException) {
            logger.error("JWT claims string is empty: ${ex.message}")
            false
        }
    }

    // Extended validation with UserDetails
    fun validateToken(token: String, userDetails: UserDetails): Boolean {
        val username = getUsernameFromToken(token)
        return username == userDetails.username && validateToken(token)
    }

    companion object {
        private val logger = LoggerFactory.getLogger(JwtTokenUtil::class.java)
    }
}