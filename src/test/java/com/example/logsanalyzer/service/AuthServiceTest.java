
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.LoginRequest;
import com.example.logsanalyzer.dto.LoginResponse;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "user@test.com",
                "parolaCriptata",
                UserRole.USER
        );
    }

    @Test
    void autentificaUtilizatorulCuDateCorecte() {
        when(userRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("parola123", "parolaCriptata"))
                .thenReturn(true);

        when(jwtService.genereazaToken(user))
                .thenReturn("token-test");

        LoginResponse rezultat = service.autentifica(
                new LoginRequest("user@test.com", "parola123")
        );

        assertEquals("token-test", rezultat.token());
        assertEquals("user@test.com", rezultat.email());
        assertEquals("USER", rezultat.role());

        verify(jwtService).genereazaToken(user);
    }

    @Test
    void respingeEmailulInexistent() {
        when(userRepository.findByEmail("gresit@test.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exceptie = assertThrows(
                ResponseStatusException.class,
                () -> service.autentifica(
                        new LoginRequest("gresit@test.com", "parola123")
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exceptie.getStatusCode());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).genereazaToken(any());
    }

    @Test
    void respingeParolaIncorecta() {
        when(userRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("gresita", "parolaCriptata"))
                .thenReturn(false);

        ResponseStatusException exceptie = assertThrows(
                ResponseStatusException.class,
                () -> service.autentifica(
                        new LoginRequest("user@test.com", "gresita")
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exceptie.getStatusCode());
        verify(jwtService, never()).genereazaToken(any());
    }

    @Test
    void respingeUtilizatorulDezactivat() {
        user.setEnabled(false);

        when(userRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(user));

        ResponseStatusException exceptie = assertThrows(
                ResponseStatusException.class,
                () -> service.autentifica(
                        new LoginRequest("user@test.com", "parola123")
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exceptie.getStatusCode());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).genereazaToken(any());
    }
}
