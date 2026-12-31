
package com.example.logsanalyzer.config;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${INITIAL_ADMIN_EMAIL:admin@example.com}")
    private String adminEmail;

    @Value("${INITIAL_ADMIN_PASSWORD:test123}")
    private String adminPassword;

    @Value("${INITIAL_USER_EMAIL:user@example.com}")
    private String userEmail;

    @Value("${INITIAL_USER_PASSWORD:test123}")
    private String userPassword;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            userRepository.save(new User(
                    adminEmail,
                    passwordEncoder.encode(adminPassword),
                    UserRole.ADMIN
            ));
        }

        if (!userRepository.existsByEmail(userEmail)) {
            userRepository.save(new User(
                    userEmail,
                    passwordEncoder.encode(userPassword),
                    UserRole.USER
            ));
        }
    }
}
