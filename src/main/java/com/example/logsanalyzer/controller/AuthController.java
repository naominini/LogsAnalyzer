package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.LoginRequest;
import com.example.logsanalyzer.dto.LoginResponse;
import com.example.logsanalyzer.dto.RegisterRequest;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.service.AuthService;
import com.example.logsanalyzer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.inregistreaza(
                request.email(),
                request.password()
        );

        return "Cont creat cu succes pentru " + user.getEmail();
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.autentifica(request);
    }
}