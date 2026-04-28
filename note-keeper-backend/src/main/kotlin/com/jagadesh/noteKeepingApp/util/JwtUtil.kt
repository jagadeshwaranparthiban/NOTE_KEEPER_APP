package com.jagadesh.noteKeepingApp.util

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil {

    private val secret = "jwt-secret-for-my-app-@07#14#21#28#"
    private val accessTokenExpirationMs = 15*60*1000 //15 minutes

    fun getKey(): SecretKey? {
        return Keys.hmacShaKeyFor(this.secret.toByteArray())
    }

    fun generateAccessToken(email: String): Map<String, Any> {
        val map: MutableMap<String, Any> = HashMap()
        val now = Date()

        val accessToken: Any = Jwts
            .builder()
            .setSubject(email)
            .setIssuedAt(now)
            .setExpiration(Date(now.time + accessTokenExpirationMs))
            .signWith(Keys.hmacShaKeyFor(secret.toByteArray()), SignatureAlgorithm.HS256)
            .compact()
        val expiryTime = Date(now.time + accessTokenExpirationMs).time

        map["accessToken"] = accessToken
        map["expiryTime"] = expiryTime
        return map
    }

    fun extractEmail(token: String): String {
        return Jwts.parserBuilder()
            .setSigningKey(secret.toByteArray())
            .build()
            .parseClaimsJws(token)
            .body
            .subject
    }
}