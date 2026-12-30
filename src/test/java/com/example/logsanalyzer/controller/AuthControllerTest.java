
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.LoginRequest;
import com.example.logsanalyzer.dto.LoginResponse;
import com.example.logsanalyzer.dto.RegisterRequest;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.service.AuthService;
import com.example.logsanalyzer.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController controller;

    @Test
    void inregistreazaUtilizatorul() {
        User user = mock(User.class);

        when(userService.inregistreaza("user@test.com", "parola123"))
                .thenReturn(user);
        when(user.getEmail()).thenReturn("user@test.com");

        RegisterRequest request = new RegisterRequest(
                "user@test.com",
                "parola123"
        );

        String rezultat = controller.register(request);

        assertEquals(
                "Cont creat cu succes pentru user@test.com",
                rezultat
        );

        verify(userService).inregistreaza("user@test.com", "parola123");
    }

    @Test
    void autentificaUtilizatorul() {
        LoginRequest request = new LoginRequest(
                "user@test.com",
                "parola123"
        );

        LoginResponse raspuns = new LoginResponse(
                "token-test",
                "user@test.com",
                "USER"
        );

        when(authService.autentifica(request)).thenReturn(raspuns);

        LoginResponse rezultat = controller.login(request);

        assertEquals("token-test", rezultat.token());
        assertEquals("user@test.com", rezultat.email());
        assertEquals("USER", rezultat.role());

        verify(authService).autentifica(request);
    }
}
