package bookrental.backend.config;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
public void run(String... args) {

    if (!userRepository.existsByEmail("admin@gmail.com")) {

        User admin = new User();
        admin.setUserName("admin");
        admin.setEmail("admin@gmail.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setAuthority("ADMIN");
        admin.setStatus("APPROVED");

        userRepository.save(admin);

        System.out.println("✅ Admin created");
    } else {
        System.out.println("ℹ️ Admin already exists");
    }
}
}