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

import java.io.IOException;
import java.util.List;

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


    if (path.startsWith("/api/auth/")) {
        filterChain.doFilter(request, response);
        return;
    }

    // 👇 everything below requires JWT
    String header = request.getHeader("Authorization");

    if (header == null || !header.startsWith("Bearer ")) {
        filterChain.doFilter(request, response);
        return;
    }

    String token = header.substring(7);

    try {
        Claims claims = jwtService.extractClaims(token);

        String username = claims.getSubject();
        String role = claims.get("role", String.class);
        String sessionId = claims.get("sessionId", String.class);

        User user = userRepository.findByEmail(username);

        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("User not found");
            return;
        }

        // ✅ DEBUG 
                System.out.println("=== JWT SESSION DEBUG ===");
                System.out.println("DB sessionId: " + user.getSessionId());
                System.out.println("Token sessionId: " + sessionId);
                System.out.println("=========================");
         
                // session check:
        // if (sessionId == null ||
        //  user.getSessionId() == null ||
        //  !sessionId.equals(user.getSessionId())) {

        //     response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        //    response.getWriter().write("Logged in from another device");
        //     return;
        //  }

        UsernamePasswordAuthenticationToken auth =
            new UsernamePasswordAuthenticationToken(
                    username,
                    null,
            List.of(new SimpleGrantedAuthority("ROLE_" + role))                );

        SecurityContextHolder.getContext().setAuthentication(auth);

    } catch (Exception e) {
        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("Invalid token");
        return;
    }

    filterChain.doFilter(request, response);
}}