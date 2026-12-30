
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
import com.example.logsanalyzer.entity.LogEntry;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.mockito.ArgumentCaptor;
import com.example.logsanalyzer.entity.LogLevel;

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

    @Mock
    private ProgressService progressService;

    private LogFileService service;

    @BeforeEach
    void setUp() {
        service = new LogFileService(
                fisiere,
                intrari,
                utilizatori,
                parser,
                parser,
                1000,
                progressService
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

    @Test
    void salveazaNivelulOriginalAlIntrarii() throws Exception {
        String linie = "2026-11-15 10:23:45 NOTICE Mesaj de monitorizare";

        ParsedLine parsata = new ParsedLine(
                LocalDateTime.of(2026, 11, 15, 10, 23, 45),
                LogLevel.OTHER,
                "Mesaj de monitorizare",
                "NOTICE"
        );

        when(parser.parseaza(linie)).thenReturn(Optional.of(parsata));

        when(fisiere.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ByteArrayInputStream continut = new ByteArrayInputStream(
                linie.getBytes(StandardCharsets.UTF_8)
        );

        service.proceseaza("test.log", continut);

        ArgumentCaptor<Iterable<LogEntry>> captor =
                ArgumentCaptor.forClass(Iterable.class);

        verify(intrari).saveAll(captor.capture());

        LogEntry salvata = captor.getValue().iterator().next();

        assertEquals(LogLevel.OTHER, salvata.getLevel());
        assertEquals("NOTICE", salvata.getOriginalLevel());
        assertEquals("Mesaj de monitorizare", salvata.getMessage());
    }
}
