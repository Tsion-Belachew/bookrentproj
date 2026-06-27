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


        // GET WALLET BALANCE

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

    // RECHARGE WALLET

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

    // UPDATE USER AUTHORITY (SUPER ADMIN ONLY)

    @PutMapping("/{userId}/authority")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> updateUserAuthority(
            @PathVariable Integer userId,
            @RequestParam String authority
    ) {
        try {
            // Validate authority
            if (authority == null || authority.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Authority cannot be empty");
            }
            
            // Validate that the authority is valid
            String validAuthority = authority.toUpperCase().trim();
            if (!validAuthority.equals("SUPER_ADMIN") && 
                !validAuthority.equals("ADMIN") && 
                !validAuthority.equals("USER")) {
                return ResponseEntity.badRequest().body("Invalid authority. Must be SUPER_ADMIN, ADMIN, or USER");
            }
            
            // Check if user exists
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            
            // Prevent demoting the last SUPER_ADMIN (optional safety check)
            if (user.getAuthority().equals("SUPER_ADMIN") && !validAuthority.equals("SUPER_ADMIN")) {
              Long    superAdminCount = userRepository.findAll().stream()
                        .filter(u -> "SUPER_ADMIN".equals(u.getAuthority()))
                        .count();
                if (superAdminCount <= 1) {
                    return ResponseEntity.badRequest().body("Cannot remove the last SUPER_ADMIN");
                }
            }
            
            // Update authority
            String oldAuthority = user.getAuthority();
            user.setAuthority(validAuthority);
            userRepository.save(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User authority updated successfully");
            response.put("userId", userId);
            response.put("email", user.getEmail());
            response.put("oldAuthority", oldAuthority);
            response.put("newAuthority", validAuthority);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error updating authority: " + e.getMessage());
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }


    // GET ALL USERS WITH AUTHORITY (SUPER ADMIN ONLY)
    @GetMapping("/with-authority")
    @PreAuthorize("hasAuthority('SUPER_ADMIN')")
    public ResponseEntity<?> getAllUsersWithAuthority() {
        try {
            List<User> users = userRepository.findAll();
            // Return only necessary fields for security
            List<Map<String, Object>> userList = users.stream()
                    .map(user -> {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", user.getId());
                        userMap.put("username", user.getUserName());
                        userMap.put("email", user.getEmail());
                        userMap.put("authority", user.getAuthority());
                        userMap.put("status", user.getStatus());
                        userMap.put("walletBalance", user.getWalletBalance());
                        return userMap;
                    })
                    .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("users", userList);
            response.put("count", userList.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error fetching users: " + e.getMessage());
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }


    // GET USER AUTHORITY (For user to check their own authority)
    @GetMapping("/my-authority")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyAuthority(Authentication auth) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return ResponseEntity.status(401).body("Not authenticated");
            }
            
            String email = auth.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Map<String, Object> response = new HashMap<>();
            response.put("authority", user.getAuthority());
            response.put("email", user.getEmail());
            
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