package com.mystery.dailyscheduleservice.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String extractUserId(String token) {
        try {
            String actualToken = token.replace("Bearer ", "").trim();
            logger.info("Extracting user ID from JWT token: {}", token);
            JwtParser parser = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build();
            Jws<Claims> claimsJws = parser.parseSignedClaims(actualToken.trim()); // 去除空白字符
            Claims claims = claimsJws.getPayload();
            return claims.getSubject();
        } catch (SignatureException e) {
            logger.error("Invalid JWT token signature", e);
        } catch (Exception e) {
            logger.error("Error extracting user ID from JWT token", e);
        }
        return null;
    }

    public boolean validateToken(String token) {
        try {
            logger.info("Validating JWT token: {}", token);
            JwtParser parser = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build();
            parser.parseSignedClaims(token.trim()); // 去除空白字符
            logger.info("JWT token is valid");
            return true;
        } catch (SignatureException e) {
            logger.error("Invalid JWT token signature", e);
        } catch (Exception e) {
            logger.error("Error validating JWT token", e);
        }
        return false;
    }
}