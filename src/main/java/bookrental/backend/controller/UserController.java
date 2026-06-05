package bookrental.backend.controller;

import bookrental.backend.entity.User;
import bookrental.backend.service.UserService;
import org.springframework.web.bind.annotation.*;
//import org.springframework.http.ResponseEntity;

import java.util.List;

//USERS API
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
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