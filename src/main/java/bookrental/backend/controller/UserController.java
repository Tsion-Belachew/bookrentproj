package bookrental.backend.controller;

import bookrental.backend.entity.User;
import bookrental.backend.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
//import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import bookrental.backend.repository.UserRepository;
import org.springframework.security.core.Authentication;
import java.util.Map;

//USERS API
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        // ADD parameters
        this.userService = userService;
          this.userRepository = userRepository;
    }

    // GET ALL USERS
 @GetMapping()
public List<User> getAllUsers() {
    return userService.getAllUsers();
}
    // APPROVE USER
    // @PutMapping("/approve/{id}")
    // public User approveUser(@PathVariable Integer id) {
    //     return userService.approveUser(id);
    // }

@GetMapping("/wallet/balance")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<?> getWalletBalance(Authentication auth) {
    try {
        System.out.println("=== GET WALLET BALANCE ===");
        System.out.println("Auth: " + auth);
        System.out.println("Auth name: " + (auth != null ? auth.getName() : "null"));
        
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> response = new HashMap<>();
        response.put("balance", user.getWalletBalance());
        response.put("email", user.getEmail());
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

@PostMapping("/wallet/recharge")
@PreAuthorize("isAuthenticated()")
public ResponseEntity<?> rechargeWallet(
        Authentication auth, 
        @RequestParam Double amount
) {
    try {
        System.out.println("=== RECHARGE WALLET ===");
        System.out.println("Amount: " + amount);
        System.out.println("Auth: " + auth);
        
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        System.out.println("Logged user = " + auth.getName());
        
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        double oldBalance = user.getWalletBalance(); //Verify Database Save
        user.setWalletBalance(oldBalance + amount);
        userRepository.save(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("balance", user.getWalletBalance());
        response.put("message", "Wallet recharged successfully from " + oldBalance + " to " + user.getWalletBalance());
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
        return ResponseEntity.status(500).body("Error: " + e.getMessage());
    }
}

    // SIGNUP
    @PostMapping("/signup")
    public User signup(@RequestBody User user) {

        if (user.getUserName() == null || user.getUserName().trim().isEmpty() ||
            user.getEmail() == null || user.getEmail().trim().isEmpty() ||
            user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("All fields are required");
        }

        user.setStatus("ACTIVE");
        user.setAuthority("USER");

        return userService.signup(user);
    }
}