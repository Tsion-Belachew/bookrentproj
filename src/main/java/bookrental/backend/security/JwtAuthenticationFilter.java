package bookrental.backend.security;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        System.out.println("🔍 FILTER PROCESSING: " + path);

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            System.out.println("⏭️ SKIPPING OPTIONS request");
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        if (path.equals("/") ||
            path.equals("/api/auth/login") ||
            path.equals("/api/auth/signup") ||
            path.equals("/api/auth/forgot-password") ||
            path.equals("/api/auth/verify-otp") ||
            path.equals("/api/auth/reset-password") ||
            path.equals("/error")) {

            System.out.println("⏭️ SKIPPING auth for: " + path);
            filterChain.doFilter(request, response);
            return;
        }

        System.out.println("🔐 VALIDATING JWT for: " + path);

        String token = null;

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.extractClaims(token);

            // ================== ONLY ADDED PART (START) ==================
        String email = claims.getSubject();
Integer tokenVersion = claims.get("tokenVersion", Integer.class);

User dbUser = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found"));

System.out.println("DB version: " + dbUser.getTokenVersion());
System.out.println("JWT version: " + tokenVersion);
System.out.println("VIDEOS JWT SERVICE");

if (!java.util.Objects.equals(dbUser.getTokenVersion(), tokenVersion)) {

    System.out.println("❌ SESSION BLOCKED (tokenVersion mismatch)");

    SecurityContextHolder.clearContext();
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.getWriter().write("Session expired");
    return;
}
            // ================== ONLY ADDED PART (END) ==================

            System.out.println("✅ Token validated successfully");
            System.out.println("📧 Subject (email): " + claims.getSubject());

            String username = claims.getSubject();
            String authority = claims.get("Authority", String.class);

            if (authority == null) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("No authority in token");
                return;
            }

            authority = authority.toUpperCase();

            Optional<User> user = userRepository.findByEmail(username);
            if (user.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("User not found");
                return;
            }

            if (!"ACTIVE".equals(user.get().getStatus())) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("User account is not active");
                return;
            }

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            List.of(new SimpleGrantedAuthority(authority))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Invalid token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}