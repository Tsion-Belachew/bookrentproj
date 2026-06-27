package bookrental.backend.service;

import bookrental.backend.dto.LoginResponse;
import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import bookrental.backend.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    private final ActivityService activityService;
    private final MailService mailService;

    @Autowired
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JavaMailSender mailSender,
            ActivityService activityService,
            MailService mailService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
        this.activityService = activityService;
        this.mailService = mailService;
    }

    // =========================
    // GET ALL USERS
    // =========================
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

   public List<User> getUsersByAuthority(String authority) {
    return userRepository.findByAuthority(authority);
}


    // =========================
    // SIGNUP (FIXED)
    // =========================
    public User signup(User user) {

        // 1. CHECK DUPLICATE EMAIL
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // 2. ENCODE PASSWORD
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 3. SET DEFAULT ROLE
        if (user.getAuthority() == null) {
            user.setAuthority("USER");
        }

        // 4. SAVE USER ONCE (IMPORTANT)
        User savedUser = userRepository.save(user);

        // 5. LOG ACTIVITY
        activityService.log(
                savedUser,
                null,
                "USER",
                "SUCCESS",
                "👤 " + savedUser.getUserName() + " registered"
        );

        // 6. RETURN SAVED USER (ONLY ONCE)
        return savedUser;
    }

    // =========================
    // LOGIN
    // =========================
 public LoginResponse login(String email, String password) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
            
    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new RuntimeException("Invalid password");
    }

    // 🔥 IMPORTANT: INCREMENT tokenVersion HERE
    if (user.getTokenVersion() == null) {
        user.setTokenVersion(0);
    }

    user.setTokenVersion(user.getTokenVersion() + 1);
    userRepository.save(user);

    // 🔥 GENERATE NEW TOKEN  Correct order - (token, userId, authority)
    String token = jwtService.generateToken(user);

    return new LoginResponse(
            token,
            user.getId(),
            user.getAuthority()
            
    );
}
    // RESET PASSWORD FLOW

public void sendOtp(String email) {

    Optional<User> userOptional = userRepository.findByEmail(email);
    User user = userOptional.orElse(null);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    String otp = String.valueOf(
            100000 + new java.util.Random().nextInt(900000)
    );

    user.setResetOtp(otp);
    user.setResetOtpExpiry(LocalDateTime.now().plusMinutes(10));

    userRepository.save(user);

    mailService.sendSimpleEmail(
            user.getEmail(),
            "BookRental Password Reset OTP",
            "Your OTP is: " + otp + "\n\nThis OTP expires in 10 minutes."
    );

    // mailSender.send(message);

    // SimpleMailMessage message = new SimpleMailMessage();

    // message.setFrom("zionschildren4@gmail.com");
    // message.setTo(user.getEmail());
    // message.setSubject("BookRental Password Reset OTP");
    // message.setText(
    //         "Your OTP is: " + otp +
    //         "\n\nThis OTP expires in 10 minutes."
    // );
}


public void verifyOtp(String email, String otp) {

    Optional<User> userOptional = userRepository.findByEmail(email);
    User user = userOptional.orElse(null);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    if (!otp.equals(user.getResetOtp())) {
        throw new RuntimeException("Invalid OTP");
    }

    if (user.getResetOtpExpiry().isBefore(LocalDateTime.now())) {
        throw new RuntimeException("OTP expired");
    }
}

public void resetPassword(
        String email,
        String otp,
        String newPassword) {

    Optional<User> userOptional = userRepository.findByEmail(email);
    User user = userOptional.orElse(null);

    if (user == null) {
        throw new RuntimeException("User not found");
    }

    if (!otp.equals(user.getResetOtp())) {
        throw new RuntimeException("Invalid OTP");
    }

    if (user.getResetOtpExpiry().isBefore(LocalDateTime.now())) {
        throw new RuntimeException("OTP expired");
    }

    user.setPassword(passwordEncoder.encode(newPassword));

    user.setResetOtp(null);
    user.setResetOtpExpiry(null);

    userRepository.save(user);
}

public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
}
}