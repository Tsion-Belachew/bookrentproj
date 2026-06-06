package bookrental.backend;

import bookrental.backend.entity.User;
import bookrental.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@ComponentScan(basePackages = "bookrental.backend") 
public class BackendAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendAppApplication.class, args);
    }

    @Bean
    CommandLineRunner run(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {

        return args -> {

            if (!userRepository.existsByEmail("admin@gmail.com")) {

                User admin = new User();

                // MATCHES YOUR ENTITY
                admin.setUserName("admin");
                admin.setEmail("admin@gmail.com");

                // 🔐 encrypted password
                admin.setPassword(passwordEncoder.encode("admin123"));

                // optional but valid (your entity supports it)
                admin.setAuthority("ADMIN");
                admin.setStatus("APPROVED");

                userRepository.save(admin);

                System.out.println(" Admin created successfully");
            }
        };
    }
}