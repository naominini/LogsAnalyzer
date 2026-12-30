package com.example.logsanalyzer.service;

import com.example.logsanalyzer.dto.UserDto;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.LogEntryRepository;
import com.example.logsanalyzer.repository.LogFileRepository;
import com.example.logsanalyzer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository utilizatori;

    @Mock
    private LogFileRepository logFileRepository;

    @Mock
    private LogEntryRepository logEntryRepository;

    @InjectMocks
    private AdminService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "user@test.com",
                "parola",
                UserRole.USER
        );
    }

    @Test
    void returneazaTotiUtilizatorii() {
        User admin = new User(
                "admin@test.com",
                "parola",
                UserRole.ADMIN
        );

        when(utilizatori.findAll()).thenReturn(List.of(user, admin));

        List<UserDto> rezultat = service.totiUtilizatorii();

        assertEquals(2, rezultat.size());
        assertEquals("user@test.com", rezultat.get(0).email());
        assertEquals("USER", rezultat.get(0).role());
        assertEquals("admin@test.com", rezultat.get(1).email());
        assertEquals("ADMIN", rezultat.get(1).role());
    }

    @Test
    void activeazaUtilizatorulDezactivat() {
        user.setEnabled(false);

        when(utilizatori.findById(1L)).thenReturn(Optional.of(user));
        when(utilizatori.save(user)).thenReturn(user);

        UserDto rezultat = service.schimbaStatusUtilizator(1L);

        assertTrue(user.isEnabled());
        assertTrue(rezultat.enabled());
        verify(utilizatori).save(user);
    }

    @Test
    void dezactiveazaUtilizatorulActiv() {
        user.setEnabled(true);

        when(utilizatori.findById(1L)).thenReturn(Optional.of(user));
        when(utilizatori.save(user)).thenReturn(user);

        UserDto rezultat = service.schimbaStatusUtilizator(1L);

        assertFalse(user.isEnabled());
        assertFalse(rezultat.enabled());
        verify(utilizatori).save(user);
    }

    @Test
    void schimbaRolulUtilizatorului() {
        when(utilizatori.findById(1L)).thenReturn(Optional.of(user));
        when(utilizatori.save(user)).thenReturn(user);

        UserDto rezultat = service.schimbaRolUtilizator(1L, "ADMIN");

        assertEquals(UserRole.ADMIN, user.getRole());
        assertEquals("ADMIN", rezultat.role());
        verify(utilizatori).save(user);
    }

    @Test
    void stergeUtilizatorulSiFisiereleSale() {
        List<LogFile> fisiere = List.of(
                new LogFile("test1.log"),
                new LogFile("test2.log")
        );

        when(utilizatori.findById(1L)).thenReturn(Optional.of(user));
        when(logFileRepository.findAllByUserIdOrderByUploadDateDesc(1L))
                .thenReturn(fisiere);

        service.stergeUtilizator(1L);

        verify(logFileRepository).deleteAll(fisiere);
        verify(utilizatori).delete(user);
    }

    @Test
    void returneazaStatisticileGenerale() {
        when(utilizatori.countByRole(UserRole.USER)).thenReturn(5L);
        when(logFileRepository.count()).thenReturn(12L);
        when(logEntryRepository.count()).thenReturn(150L);

        Map<String, Long> rezultat = service.statisticiGenerale();

        assertEquals(5L, rezultat.get("utilizatori"));
        assertEquals(12L, rezultat.get("fisiere"));
        assertEquals(150L, rezultat.get("intrari"));
    }

    @Test
    void aruncaExceptieCandUtilizatorulNuExista() {
        when(utilizatori.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.schimbaStatusUtilizator(99L)
        );

        verify(utilizatori, never()).save(any());
    }
}