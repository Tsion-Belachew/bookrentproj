package bookrental.backend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;
import bookrental.backend.entity.User;
import java.util.Map;


@Service
public class JwtService {

    private static final String SECRET =
            "my-secret-key-my-secret-key-my-secret-key";

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // ✅ EXISTING METHOD - Keep this for backwards compatibility
    public String generateToken(User user) {
        System.out.println("VIDEOS JWT SERVICE");

        Map<String, Object> claims = new HashMap<>();
        claims.put("Authority", user.getAuthority().toUpperCase());
        claims.put("tokenVersion", user.getTokenVersion());
        claims.put("jti", UUID.randomUUID().toString());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ NEW METHOD - Use this for login with specific token version
    public String generateToken(String email, String authority, Integer tokenVersion) {
        System.out.println("🆕 Generating token with version: " + tokenVersion + " for: " + email);

        Map<String, Object> claims = new HashMap<>();
        claims.put("Authority", authority.toUpperCase());
        claims.put("tokenVersion", tokenVersion);  // ✅ CRITICAL
        claims.put("jti", UUID.randomUUID().toString());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24 hours
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ USED BY FILTER - Extract all claims
    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ Extract token version specifically
    public Integer extractVersion(String token) {
        Claims claims = extractAllClaims(token);
        return (Integer) claims.get("tokenVersion");
    }

    // ✅ Extract all claims (internal use)
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ Get signing key
    private Key getSigningKey() {
        return key;
    }
}