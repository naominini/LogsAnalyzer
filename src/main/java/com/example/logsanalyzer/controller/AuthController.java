
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.RegisterRequest;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@RequestBody RegisterRequest request) {
        User user = userService.inregistreaza(
                request.email(),
                request.password()
        );

        return "Cont creat cu succes pentru " + user.getEmail();
    }
}
