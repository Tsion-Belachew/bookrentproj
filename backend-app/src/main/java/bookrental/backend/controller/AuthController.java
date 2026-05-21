package bookrental.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.security.JwtService;
import bookrental.backend.service.UserService;
import bookrental.backend.dto.LoginRequest;
import bookrental.backend.dto.LoginResponse;
import bookrental.backend.dto.RegisterRequest;
import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {


    private final UserService userService;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService,
                         UserService userService) {
       
        this.userService = userService;

    }

    // ================= LOGIN =================
 @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest request) {

    LoginResponse response = userService.login(
            request.getEmail(),
            request.getPassword()
    );

    //User user = userRepository.findByEmail(request.getEmail());

    return ResponseEntity.ok(response);
}

    // ================= SIGNUP =================
    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        
          try {

        User user = new User();
        user.setUserName(req.getUserName());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword()); // password encode is in service
        //user.setRole("ROLE_USER");  ✅ IMPORTANT FIX
        //user.setStatus("PENDING");
        userService.signup(user);
        
        return ResponseEntity.ok(Map.of(
        "message", "Signup successful"
));
    }
catch (RuntimeException e) {
        return ResponseEntity.badRequest().body(
            Map.of("message", e.getMessage())
        );
    }
}
}