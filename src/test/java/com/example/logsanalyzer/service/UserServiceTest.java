package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    @Test
    void inregistreazaUtilizatorul() {
        when(userRepository.existsByEmail("user@test.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("parola123"))
                .thenReturn("parolaCriptata");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User rezultat = service.inregistreaza("user@test.com", "parola123");

        assertNotNull(rezultat);
        assertEquals("user@test.com", rezultat.getEmail());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void cripteazaParolaInainteDeSalvare() {
        when(userRepository.existsByEmail("user@test.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("parola123"))
                .thenReturn("parolaCriptata");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User rezultat = service.inregistreaza("user@test.com", "parola123");

        assertEquals("parolaCriptata", rezultat.getPassword());
        verify(passwordEncoder).encode("parola123");
    }

    @Test
    void atribuieRolulImplicitUser() {
        when(userRepository.existsByEmail("user@test.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("parola123"))
                .thenReturn("parolaCriptata");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User rezultat = service.inregistreaza("user@test.com", "parola123");

        assertEquals(UserRole.USER, rezultat.getRole());
    }

    @Test
    void respingeEmailulDejaFolosit() {
        when(userRepository.existsByEmail("user@test.com"))
                .thenReturn(true);

        IllegalArgumentException exceptie = assertThrows(
                IllegalArgumentException.class,
                () -> service.inregistreaza("user@test.com", "parola123")
        );

        assertEquals("Emailul este deja folosit.", exceptie.getMessage());

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(User.class));
    }
}