
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User inregistreaza(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Emailul este deja folosit.");
        }

        User user = new User(
                email,
                passwordEncoder.encode(password),
                UserRole.USER
        );

        return userRepository.save(user);
    }
}
