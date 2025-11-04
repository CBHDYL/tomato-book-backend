package utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import entity.User;
/**
 * JWT Utility class for generating and parsing tokens (based on JJWT 0.12.x)
 */
public class JwtUtil {

    /**
     * Secret key: recommended to use a Base64-encoded string with length >= 512 bits (required for HS512).
     * In production, store this in a secure configuration file or environment variable.
     */
    private static final String SECRET_KEY = "fYulxNQ6utqvdvDbhjBrwiF0BkKYDoQQTUBXmWf0F5lZMNHY+D8qtnYQXSami0im" +
            "97mPSiPgYdNI43h+RMVPmQ==";

    /** Token expiration time: 24 hours */
    private static final long EXPIRATION = 24 * 60 * 60 * 1000L;

    /** Build signing key for JWT */
    private static SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /** Generate JWT token */
    public static String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + EXPIRATION);

        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    /** Parse claims from JWT token */
    private static Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Extract username from token */
    public static String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /** Validate token */
    public static boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
