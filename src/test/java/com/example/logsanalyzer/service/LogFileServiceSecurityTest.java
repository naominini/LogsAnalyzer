
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.exception.ResursaNegasitaException;
import com.example.logsanalyzer.repository.LogEntryRepository;
import com.example.logsanalyzer.repository.LogFileRepository;
import com.example.logsanalyzer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogFileServiceSecurityTest {

    @Mock
    private LogFileRepository fisiere;

    @Mock
    private LogEntryRepository intrari;

    @Mock
    private UserRepository utilizatori;

    @Mock
    private LogParser parser;

    private LogFileService service;

    @BeforeEach
    void setUp() {
        service = new LogFileService(
                fisiere,
                intrari,
                utilizatori,
                parser,
                parser,
                1000
        );

        User user = new User(
                "user@test.com",
                "parola",
                UserRole.USER
        );

        ReflectionTestUtils.setField(user, "id", 1L);

        when(utilizatori.findByEmail("user@test.com"))
                .thenReturn(Optional.of(user));

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user@test.com",
                        null
                )
        );
    }

    @AfterEach
    void curataContextul() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void utilizatorulVedeDoarFisiereleProprii() {
        when(fisiere.findAllByUserIdOrderByUploadDateDesc(1L))
                .thenReturn(List.of());

        assertTrue(service.toateFisierele().isEmpty());

        verify(fisiere).findAllByUserIdOrderByUploadDateDesc(1L);
    }

    @Test
    void utilizatorulNuPoateAccesaIntrariDinFisierulAltuiUtilizator() {
        when(fisiere.existsByIdAndUserId(10L, 1L))
                .thenReturn(false);

        assertThrows(
                ResursaNegasitaException.class,
                () -> service.intrari(10L, null, PageRequest.of(0, 50))
        );

        verify(intrari, never()).findByLogFileId(10L, PageRequest.of(0, 50));
    }

    @Test
    void utilizatorulNuPoateAccesaStatisticileAltuiUtilizator() {
        when(fisiere.existsByIdAndUserId(10L, 1L))
                .thenReturn(false);

        assertThrows(
                ResursaNegasitaException.class,
                () -> service.statistici(10L)
        );

        verify(intrari, never()).countByLevel(10L);
    }

    @Test
    void utilizatorulNuPoateNumaraIntrariDinFisierulAltuiUtilizator() {
        when(fisiere.existsByIdAndUserId(10L, 1L))
                .thenReturn(false);

        assertThrows(
                ResursaNegasitaException.class,
                () -> service.numarIntrari(10L)
        );

        verify(intrari, never()).countByLogFileId(10L);
    }
}
