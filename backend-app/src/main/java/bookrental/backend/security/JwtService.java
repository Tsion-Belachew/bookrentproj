package bookrental.backend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.UUID;


@Service
public class JwtService {

    private static final String SECRET =
            "my-secret-key-my-secret-key-my-secret-key";

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // ✅ FIXED METHOD (MATCHES YOUR CONTROLLER)
public String generateToken(String email, String role, String sessionId) {

    return Jwts.builder()
            .setSubject(email)
            .claim("role", role.replace("ROLE_", "").toUpperCase()) // ✅ FIX HERE role prefix
            .claim("sessionId", sessionId)
            .claim("jti", UUID.randomUUID().toString()) // ✅ ADD THIS LINE HERE

            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
            .signWith(key)
            .compact();
}

    // ✅ USED BY FILTER
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}