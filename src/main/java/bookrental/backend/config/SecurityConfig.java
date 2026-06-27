package bookrental.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Arrays;
import bookrental.backend.security.JwtAuthenticationFilter;

@Configuration

@EnableMethodSecurity(prePostEnabled = true)
@EnableWebSecurity

public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // Constructor injection
    public SecurityConfig(UserDetailsService userDetailsService, 
                         JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // SINGLE CORS CONFIG (ONLY HERE)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true); // Required for cookies
        config.addExposedHeader("Set-Cookie");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .userDetailsService(userDetailsService)  // Now this works
                .authorizeHttpRequests(auth -> auth
                        // PUBLIC AUTH ENDPOINTS
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/signup",
                                "/api/auth/forgot-password",
                                "/api/auth/verify-otp",
                                "/api/auth/reset-password")
                        .permitAll()
                        
    // Books endpoints - allow both USER and ADMIN to see approved books
    .requestMatchers("/api/books/approved").hasAnyAuthority("USER", "ADMIN")
    .requestMatchers("/api/books/all", "/api/books/pending").hasAnyAuthority("ADMIN" ,"SUPER_ADMIN")
    .requestMatchers("/api/books/**").hasAnyAuthority("USER", "ADMIN")
    .requestMatchers("/api/books/submit").hasAuthority("ADMIN")
   .requestMatchers("/api/books/approve/**", "/api/books/reject/**", "/api/books/pending").hasAuthority("SUPER_ADMIN")
    // Public endpoints
.requestMatchers("/api/auth/**").permitAll()
.requestMatchers("/api/books/approved").permitAll()

// Super Admin only endpoints
.requestMatchers("/api/super/books/**").hasAuthority("SUPER_ADMIN")

// Admin endpoints
.requestMatchers("/api/books/submit/**").hasAuthority("ADMIN")
.requestMatchers("/api/books/all").hasAnyAuthority("ADMIN", "SUPER_ADMIN")
// Super Admin only endpoints - Must match @PreAuthorize
.requestMatchers("/api/super/books/**").hasAuthority("SUPER_ADMIN")
.requestMatchers("/api/books/all").hasAnyAuthority("ADMIN", "SUPER_ADMIN")


                        .requestMatchers("/api/borrow/approve/**",
                                "/api/borrow/reject/**",
                                "/api/borrow/delete/**",
                                "/api/borrow/stats",
                                "/api/reports/**")
                        .hasAuthority("ADMIN")
                        
                        .requestMatchers("/api/borrow/request/**").hasAuthority("USER")
                        
                        .requestMatchers("/api/borrow/my/**",
                                "/api/borrow/return/**",
                                "/api/borrow/**")
                        .hasAnyAuthority("USER", "ADMIN")
                        
                        .requestMatchers("/api/books/**").hasAnyAuthority("USER", "ADMIN")
                        
                        .requestMatchers("/api/users/**").hasAuthority("ADMIN")
                        
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}