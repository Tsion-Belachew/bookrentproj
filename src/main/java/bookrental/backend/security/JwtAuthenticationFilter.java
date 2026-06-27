
package bookrental.backend.security;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.service.SessionManagementService;
import bookrental.backend.service.UserService;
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
import org.springframework.context.annotation.Lazy;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    // private final JwtUtil jwtUtil;
    private final UserService userService;
    private final SessionManagementService sessionManagementService;
    private final TokenBlacklist tokenBlacklist;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            // JwtUtil jwtUtil,
            JwtService jwtService,
            @Lazy UserService userService,
            SessionManagementService sessionManagementService,
            TokenBlacklist tokenBlacklist,
            UserRepository userRepository)  // Added UserRepository parameter
            {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        // this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.sessionManagementService = sessionManagementService;
        this.tokenBlacklist = tokenBlacklist;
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

    // COMPLETELY SKIP all public endpoints - NO processing at all
    if (path.equals("/") ||
        path.equals("/api/auth/login") ||
        path.equals("/api/auth/signup") ||
        path.equals("/api/auth/forgot-password") ||
        path.equals("/api/auth/verify-otp") ||
        path.equals("/api/auth/reset-password") ||
        path.equals("/") ||
        path.equals("/error")) {
        System.out.println("⏭️ SKIPPING auth for: " + path);
        filterChain.doFilter(request, response);
        return;  // ← EARLY RETURN - nothing else runs
    }

    // Everything below this point ONLY runs for protected endpoints
    System.out.println("🔐 VALIDATING JWT for: " + path);

    String token = null;

   
    // ✅ FIRST: Try to get token from Authorization header
    String authHeader = request.getHeader("Authorization");
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
        token = authHeader.substring(7);
        System.out.println("✅ Token found in Authorization header");
    }

    // ✅ SECOND: Try to get token from cookie (fallback)
    if (token == null && request.getCookies() != null) {
        for (Cookie cookie : request.getCookies()) {
            if ("token".equals(cookie.getName())) {
                token = cookie.getValue();
                System.out.println("✅ Token found in cookie");
                break;
            }
        }
    }

    if (token == null) {
        System.out.println("❌ No token found");
        filterChain.doFilter(request, response);
        return;
    }

    try {
        Claims claims = jwtService.extractClaims(token);

        // ================== ONLY ADDED PART (START) ==================
        String email = claims.getSubject();
        Integer tokenVersion = claims.get("tokenVersion", Integer.class);
        // Fixed the syntax error here (removed extra /)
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

        // ✅ NEW: SINGLE SESSION MANAGEMENT - Check if this is the active session
        String activeToken = sessionManagementService.getActiveSessionId(email);
        if (activeToken == null || !activeToken.equals(token)) {
            System.out.println("❌ SESSION BLOCKED (Not the active session - another login detected)");
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Your session has been terminated because you logged in from another location");
            // Blacklist this token as it's no Integerer valid
            tokenBlacklist.blacklistToken(token);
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
}}