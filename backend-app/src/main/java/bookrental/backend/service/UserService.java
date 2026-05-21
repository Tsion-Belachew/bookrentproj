package bookrental.backend.service;

import bookrental.backend.dto.LoginResponse;
import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.security.JwtService;

//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.UUID;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    // @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder ,  JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;

    }

    // ✅ GET ALL USERS
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ APPROVE USER
    public User approveUser(Integer id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setStatus("APPROVED");
        return userRepository.save(user);
    }

    // ✅ SIGNUP (HASH PASSWORD)

    public User signup(User user) {

        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new RuntimeException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword())); // 🔐 BCrypt
        if (user.getRole() == null) {
        user.setRole("ROLE_USER");
    }

    if (user.getStatus() == null) {
        user.setStatus("PENDING");
    }

        return userRepository.save(user);
    }

    // ✅ LOGIN (BCrypt + status check)
   public LoginResponse  login(String email, String password) {

    User user = userRepository.findByEmail(email);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new RuntimeException("Invalid password");
    }
     if (user.getPassword() == null || user.getPassword().isBlank()) {
        throw new RuntimeException("Password is required");
    }

    if (!"APPROVED".equals(user.getStatus())) {
        throw new RuntimeException("Account not approved");
    }

    // ✅ create or generate session
    String sessionId = UUID.randomUUID().toString();
    
    // save FIRST
    user.setSessionId(sessionId);   // update user session id on login
    userRepository.save(user);   // save to DB

    // ✅ THEN generate JWT token using SAME sessionId
    String token = jwtService.generateToken(
            user.getEmail(),
            user.getRole(),
            sessionId  // pass new one
    );
    return new LoginResponse(token, user.getRole(), user.getId());

}}