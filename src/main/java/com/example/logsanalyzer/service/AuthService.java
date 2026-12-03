
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.LoginRequest;
import com.example.logsanalyzer.dto.LoginResponse;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse autentifica(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Email sau parola incorecta."
                ));

        if (!user.isEnabled() ||
                !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Email sau parola incorecta."
            );
        }

        String token = jwtService.genereazaToken(user);

        return new LoginResponse(
                token,
                user.getEmail(),
                user.getRole().name()
        );
    }
}
