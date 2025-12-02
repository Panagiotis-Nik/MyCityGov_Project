package gr.hua.dit.project.mycitygov.core.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for JWT token generation and validation.
 */
@Component
public class JwtUtils {

    // @future Get from application properties (Base64 encoded string)
    private static final String JWT_SECRET = "42a3f78e4d9c0a6b5c3e8f1d2b4a7c0e8d6f9a2c1b3e5d7f0a9b8c7d6e5f4a3b";
    private static final long JWT_EXPIRATION_MS = 86400000; // 24 hours

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(JWT_SECRET));
    }

    public String generateJwtToken(Authentication authentication) {
        // Must cast to ApplicationUserDetails to access custom fields
        final ApplicationUserDetails userDetails = (ApplicationUserDetails) authentication.getPrincipal();

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userDetails.userId()); // Use userId() method
        claims.put("userType", userDetails.type().name());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject((userDetails.getUsername()))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION_MS))
                .signWith(key(), SignatureAlgorithm.HS512)
                .compact();
    }

    public String getUsernameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key()).build().parse(authToken);
            return true;
        } catch (Exception e) {
            // Log error
            return false;
        }
    }
}