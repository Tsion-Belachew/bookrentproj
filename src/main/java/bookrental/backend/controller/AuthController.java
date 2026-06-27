package bookrental.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.security.JwtService;
import bookrental.backend.service.UserService;
import bookrental.backend.service.SessionManagementService;  // ✅ ADD THIS IMPORT
import bookrental.backend.dto.LoginRequest;
import bookrental.backend.dto.LoginResponse;
import bookrental.backend.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/api/auth")
// @CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")  
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final SessionManagementService sessionManagementService;  // ✅ ADD THIS FIELD

    public AuthController(UserService userService, JwtService jwtService, UserRepository userRepository, SessionManagementService sessionManagementService) {  // ✅ ADD TO CONSTRUCTOR
        this.userService = userService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.sessionManagementService = sessionManagementService;  // ✅ ADD THIS
    }

    // ================= LOGIN =================
    @PostMapping("/login")

    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        System.out.println("LOGIN CONTROLLER HIT");
        System.out.println("EMAIL: " + request.getEmail());

        // 1. FIND USER
        User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. VERIFY PASSWORD (KEEP YOUR EXISTING LOGIC INSIDE SERVICE)
        LoginResponse response = userService.login(
                request.getEmail(),
                request.getPassword()
        );

        // 3. 🔥 INCREMENT TOKEN VERSION (FOR SINGLE SESSION)
        Integer newTokenVersion = user.getTokenVersion() == null ? 1 : user.getTokenVersion() + 1;
        user.setTokenVersion(newTokenVersion);
        userRepository.save(user);
        System.out.println("🆕 New token version: " + newTokenVersion);

        // 4. ✅ GENERATE NEW TOKEN USING THE NEW VERSION
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getAuthority(),
                newTokenVersion  // ✅ Use the NEW version!
        );
        System.out.println("🆕 Generated token with version: " + newTokenVersion);

        // 5. ✅ REGISTER SESSION WITH THE NEW TOKEN
        sessionManagementService.registerSession(user.getEmail(), token);
        System.out.println("✅ Session registered for: " + user.getEmail());

        // 6. UPDATE RESPONSE WITH THE NEW TOKEN
        response.setToken(token);  // ✅ Set the new token in response

        // 7. CREATE COOKIE
        ResponseCookie cookie = ResponseCookie.from("token", token)
                .httpOnly(true)
                .secure(false) // true in production
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

// ✅ ADD THIS HELPER METHOD
private String getDisplayName(User user) {
    String authority = user.getAuthority();
    
    // Check for super admin (adjust based on your role naming)
    if ("SUPER_ADMIN".equalsIgnoreCase(authority) || "SUPER_ADMIN".equalsIgnoreCase(authority)) {
        return "Super Admin";
    } 
    // Check for admin
    else if ("ADMIN".equalsIgnoreCase(authority) || "ADMIN".equalsIgnoreCase(authority)) {
        return "Admin";
    } 
    // Regular user
    else {
        return user.getUserName(); // or user.getEmail()
    }
}


    // ================= SIGNUP =================
    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {

        try {
            User user = new User();
            user.setUserName(req.getUserName());
            user.setPhoneNumber(req.getPhoneNumber());
            user.setEmail(req.getEmail());
            user.setPassword(req.getPassword());
            user.setAuthority("USER");
            user.setStatus("ACTIVE");

            userService.signup(user);

            return ResponseEntity.ok(Map.of(
                    "message", "Signup successful"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));
        }
    }

    // ================= SEND OTP =================
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {

        String email = body.get("email");

        System.out.println("Forgot password request for: " + email);

        userService.sendOtp(email);

        return ResponseEntity.ok(Map.of(
                "message", "OTP sent successfully"));
    }

    // ================= VERIFY OTP =================
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {

        String email = body.get("email");
        String otp = body.get("otp");

        userService.verifyOtp(email, otp);

        return ResponseEntity.ok(Map.of(
                "message", "OTP verified successfully"));
    }

    // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {

        String email = body.get("email");
        String newPassword = body.get("newPassword");
        String otp = body.get("otp");

        userService.resetPassword(email, otp, newPassword);

        return ResponseEntity.ok(Map.of(
                "message", "Password reset successful"));
    }

    // ================= LOGOUT =================
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(false) // true in production (HTTPS)
                .path("/")
                .maxAge(0) // immediately delete cookie
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkAuth(Authentication authentication) {

        if (authentication == null) {
            return ResponseEntity.ok(false);
        }

        if (!authentication.isAuthenticated()) {
            return ResponseEntity.ok(false);
        }

        if (authentication.getPrincipal() instanceof String principal
                && principal.equals("anonymousUser")) {
            return ResponseEntity.ok(false);
        }

        return ResponseEntity.ok(true);
    }
}