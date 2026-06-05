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

        // Handle OPTIONS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            System.out.println("⏭️ SKIPPING OPTIONS request");
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // ONLY skip truly public endpoints (NOT including /api/auth/check)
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

        // READ TOKEN FROM COOKIE
        if (request.getCookies() != null) {
            System.out.println("🍪 Cookies found: " + request.getCookies().length);
            for (Cookie cookie : request.getCookies()) {
                System.out.println("Cookie: " + cookie.getName() + " = " + cookie.getValue());
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    System.out.println("✅ Token found in cookie");
                    break;
                }
            }
        } else {
            System.out.println("❌ No cookies in request");
        }

        if (token == null) {
            System.out.println("❌ No token found, continuing without auth");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtService.extractClaims(token);
            System.out.println("✅ Token validated successfully");
            System.out.println("📧 Subject (email): " + claims.getSubject());

            String username = claims.getSubject();
            String authority = claims.get("Authority", String.class);
            
            System.out.println("🔑 Authority from token: '" + authority + "'");

            if (authority == null) {
                System.out.println("❌ CRITICAL: No authority found in token!");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("No authority in token");
                return;
            }

            // Normalize to uppercase
            authority = authority.toUpperCase();
            System.out.println("🔑 Normalized authority: '" + authority + "'");

            // Verify user exists in database
            Optional<User> user = userRepository.findByEmail(username);
            if (user.isEmpty()) {
                System.out.println("❌ User not found in database: " + username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("User not found");
                return;
            }

            System.out.println("👤 User found: " + user.get().getEmail() + ", DB authority: " + user.get().getAuthority());

            // Check if user is active
            if (!"ACTIVE".equals(user.get().getStatus())) {
                System.out.println("❌ User is not active: " + username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("User account is not active");
                return;
            }

            // Create authentication with the authority
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority(authority)));

            SecurityContextHolder.getContext().setAuthentication(auth);

            System.out.println("✅ AUTHENTICATION SET SUCCESSFULLY!");
            System.out.println("✅ Role: " + authority);

        } catch (Exception e) {
            System.out.println("❌ Token validation failed: " + e.getMessage());
            e.printStackTrace();
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Invalid token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}



// package bookrental.backend.security;

// import bookrental.backend.entity.User;
// import bookrental.backend.repository.UserRepository;
// import io.jsonwebtoken.Claims;
// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;
// import jakarta.servlet.http.Cookie; // make sure this import exists
// import java.io.IOException;
// import java.util.List;
// import java.util.Optional;

// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     private final JwtService jwtService;
//     private final UserRepository userRepository;

//     public JwtAuthenticationFilter(JwtService jwtService,
//             UserRepository userRepository) {
//         this.jwtService = jwtService;
//         this.userRepository = userRepository;
//     }

//     @Override
// protected void doFilterInternal(HttpServletRequest request,
//                                 HttpServletResponse response,
//                                 FilterChain filterChain)
//         throws ServletException, IOException {

//     String path = request.getRequestURI();
//     System.out.println("🔍 FILTER PROCESSING: " + path);

//     if (path.equals("/") ||
//         path.equals("/api/auth/login") ||
//         path.equals("/api/auth/signup") ||
//         path.equals("/api/auth/forgot-password") ||
//         path.equals("/api/auth/verify-otp") ||
//         path.equals("/api/auth/reset-password") ||
//         path.equals("/error")) {
//         System.out.println("⏭️ SKIPPING auth for: " + path);
//         filterChain.doFilter(request, response);
//         return;
//     }

//     System.out.println("🔐 VALIDATING JWT for: " + path);

//     String token = null;

//     // READ TOKEN FROM COOKIE
//     if (request.getCookies() != null) {
//         System.out.println("🍪 Cookies found: " + request.getCookies().length);
//         for (Cookie cookie : request.getCookies()) {
//             System.out.println("Cookie: " + cookie.getName() + " = " + cookie.getValue());
//             if ("token".equals(cookie.getName())) {
//                 token = cookie.getValue();
//                 System.out.println("✅ Token found in cookie: " + token.substring(0, Math.min(50, token.length())) + "...");
//                 break;
//             }
//         }
//     } else {
//         System.out.println("❌ No cookies in request");
//     }

//     if (token == null) {
//         System.out.println("❌ No token found, continuing without auth");
//         filterChain.doFilter(request, response);
//         return;
//     }

//     try {
//         Claims claims = jwtService.extractClaims(token);
//         System.out.println("✅ Token validated successfully");
//         System.out.println("📧 Subject (email): " + claims.getSubject());
//         System.out.println("📦 All claims: " + claims);
        
//         // Try different ways to get the authority
//         String authority1 = claims.get("Authority", String.class);
//         String authority2 = claims.get("authority", String.class);
//         String authority3 = claims.get("roles", String.class);
        
//         System.out.println("🔑 Authority from 'Authority': '" + authority1 + "'");
//         System.out.println("🔑 Authority from 'authority': '" + authority2 + "'");
//         System.out.println("🔑 Authority from 'roles': '" + authority3 + "'");
        
//         String username = claims.getSubject();
//         String authority = authority1; // Use the one from 'Authority'
        
//         if (authority == null) {
//             System.out.println("❌ CRITICAL: No authority found in token!");
//             response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//             response.getWriter().write("No authority in token");
//             return;
//         }
        
//         // Normalize to uppercase
//         authority = authority.toUpperCase();
//         System.out.println("🔑 Normalized authority: '" + authority + "'");

//         // Verify user exists in database
//         Optional<User> user = userRepository.findByEmail(username);
//         if (user.isEmpty()) {
//             System.out.println("❌ User not found in database: " + username);
//             response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//             response.getWriter().write("User not found");
//             return;
//         }
        
//         System.out.println("👤 User found: " + user.get().getEmail() + ", DB authority: " + user.get().getAuthority());

//         // Check if user is active
//         if (!"ACTIVE".equals(user.get().getStatus())) {
//             System.out.println("❌ User is not active: " + username);
//             response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//             response.getWriter().write("User account is not active");
//             return;
//         }

//         // Create authentication with the authority
//         UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
//                 username,
//                 null,
//                 List.of(new SimpleGrantedAuthority(authority)));

//         SecurityContextHolder.getContext().setAuthentication(auth);
        
//         System.out.println("✅ AUTHENTICATION SET SUCCESSFULLY!");
//         System.out.println("✅ Authentication object: " + SecurityContextHolder.getContext().getAuthentication());
//         System.out.println("✅ Authorities: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());

//     } catch (Exception e) {
//         System.out.println("❌ Token validation failed: " + e.getMessage());
//         e.printStackTrace();
//         SecurityContextHolder.clearContext();
//         response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//         response.getWriter().write("Invalid token: " + e.getMessage());
//         return;
//     }

//     filterChain.doFilter(request, response);


//      protected void doFilterInternal(HttpServletRequest request,
//      HttpServletResponse response,
//     // FilterChain filterChain)
//     // throws ServletException, IOException {

//     // String path = request.getRequestURI();

//     // // SKIP JWT FOR AUTH ENDPOINTS (PLACE HERE)
//     if (
//     path.equals("/api/auth/login") ||
//     path.equals("/api/auth/register") ||
//     path.equals("/api/auth/forgot-password") ||
//     path.equals("/api/auth/reset-password") ||
//     path.equals("/api/auth/check") ||
//     path.equals("/error")
//     ) { filterChain.doFilter(request, response);
//     return;
//     }

//     // // everything below requires JWT
//     // String token = null;

//     // // READ TOKEN FROM COOKIE
//     // if (request.getCookies() != null) {
//     // for (Cookie cookie : request.getCookies()) {
//     // if ("token".equals(cookie.getName())) {
//     // token = cookie.getValue();
//     // break;
//     // }
//     // }
//     // }

//     // // if no token → skip authentication
//     // if (token == null) {
//     // filterChain.doFilter(request, response);
//     // return;
//     // }

//     // // String token = header.substring(7);

//     // try {
//     // Claims claims = jwtService.extractClaims(token);

//     // String username = claims.getSubject();
//     // String authority = claims.get("authority", String.class);
//     // String sessionId = claims.get("sessionId", String.class); //single active
//     // sessionS

//     // Optional<User> user = userRepository.findByEmail(username);

//     // if (user.isEmpty()) {
//     // response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//     // response.getWriter().write("User not found");
//     // return;
//     // }

//     // UsernamePasswordAuthenticationToken auth =
//     // new UsernamePasswordAuthenticationToken(
//     // username,
//     // null,
//     // List.of(new SimpleGrantedAuthority(authority))
//     // );

//     // SecurityContextHolder.getContext().setAuthentication(auth);

//     // } catch (Exception e) {
//     // SecurityContextHolder.clearContext();
//     // response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//     // response.getWriter().write("Invalid token");
//     // return;
//     // }

//     // filterChain.doFilter(request, response);
//     // }
// }}