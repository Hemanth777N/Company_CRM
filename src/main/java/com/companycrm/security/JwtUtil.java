package com.companycrm.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Utility class for token operations
 * Handles generation, validation, and extraction of JWT tokens
 */
@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private long jwtExpirationMs;

    /**
     * Get the signing key for JWT operations
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Generate JWT token from Authentication object
     *
     * @param authentication Spring Security authentication object
     * @return JWT token string
     */
    public String generateTokenFromAuthentication(Authentication authentication) {
        String email = authentication.getName();
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(auth -> auth.getAuthority().replace("ROLE_", ""))
                .orElse("USER");

        return generateToken(email, role);
    }

    /**
     * Generate JWT token with email and role
     *
     * @param email user email
     * @param role user role
     * @return JWT token string
     */
    public String generateToken(String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(email)
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Generate JWT token with additional claims
     *
     * @param email user email
     * @param role user role
     * @param additionalClaims extra claims to include in token
     * @return JWT token string
     */
    public String generateTokenWithClaims(String email, String role, Map<String, Object> additionalClaims) {
        Map<String, Object> claims = new HashMap<>(additionalClaims);
        claims.put("role", role);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(email)
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Extract email from JWT token
     *
     * @param token JWT token
     * @return email address
     */
    public String getEmailFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (ExpiredJwtException e) {
            logger.error("Token is expired: {}", e.getMessage());
            return null;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return null;
        } catch (JwtException e) {
            logger.error("JWT token validation failed: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract role from JWT token
     *
     * @param token JWT token
     * @return user role
     */
    public String getRoleFromToken(String token) {
        try {
            return (String) Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("role");
        } catch (JwtException e) {
            logger.error("Failed to extract role from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extract all claims from JWT token
     *
     * @param token JWT token
     * @return claims map
     */
    public Map<String, Object> getAllClaimsFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return new HashMap<>(claims);
        } catch (JwtException e) {
            logger.error("Failed to extract claims from token: {}", e.getMessage());
            return new HashMap<>();
        }
    }

    /**
     * Get token expiration date
     *
     * @param token JWT token
     * @return expiration date
     */
    public Date getExpirationDateFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getExpiration();
        } catch (JwtException e) {
            logger.error("Failed to extract expiration date from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Check if token is expired
     *
     * @param token JWT token
     * @return true if expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        Date expirationDate = getExpirationDateFromToken(token);
        return expirationDate != null && expirationDate.before(new Date());
    }

    /**
     * Validate JWT token
     *
     * @param token JWT token
     * @return true if valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
            return false;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return false;
        } catch (SignatureException e) {
            logger.error("JWT signature validation failed: {}", e.getMessage());
            return false;
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
            return false;
        } catch (JwtException e) {
            logger.error("JWT token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get time until token expiration (in milliseconds)
     *
     * @param token JWT token
     * @return milliseconds until expiration, or -1 if expired/invalid
     */
    public long getTimeUntilExpiration(String token) {
        Date expirationDate = getExpirationDateFromToken(token);
        if (expirationDate == null) {
            return -1;
        }

        long timeUntilExpiration = expirationDate.getTime() - System.currentTimeMillis();
        return Math.max(timeUntilExpiration, -1);
    }

    /**
     * Check if token will expire within specified milliseconds
     *
     * @param token JWT token
     * @param milliseconds time window in milliseconds
     * @return true if will expire within window
     */
    public boolean willExpireWithin(String token, long milliseconds) {
        long timeUntilExpiration = getTimeUntilExpiration(token);
        return timeUntilExpiration >= 0 && timeUntilExpiration < milliseconds;
    }

    /**
     * Get token issue date
     *
     * @param token JWT token
     * @return issue date
     */
    public Date getIssuedAtDateFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getIssuedAt();
        } catch (JwtException e) {
            logger.error("Failed to extract issued at date from token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Get JWT expiration time in seconds
     *
     * @return expiration time in seconds
     */
    public long getJwtExpirationSeconds() {
        return jwtExpirationMs / 1000;
    }
}

