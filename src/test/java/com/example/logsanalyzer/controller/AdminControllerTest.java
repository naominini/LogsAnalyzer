
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.UserDto;
import com.example.logsanalyzer.service.AdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private AdminService service;

    @InjectMocks
    private AdminController controller;

    @Test
    void returneazaTotiUtilizatorii() {
        List<UserDto> utilizatori = List.of(
                new UserDto(1L, "user@test.com", "USER", true),
                new UserDto(2L, "admin@test.com", "ADMIN", true)
        );

        when(service.totiUtilizatorii()).thenReturn(utilizatori);

        List<UserDto> rezultat = controller.totiUtilizatorii();

        assertEquals(2, rezultat.size());
        assertEquals(utilizatori, rezultat);
        verify(service).totiUtilizatorii();
    }

    @Test
    void schimbaStatusulUtilizatorului() {
        UserDto utilizator = new UserDto(
                1L, "user@test.com", "USER", false
        );

        when(service.schimbaStatusUtilizator(1L))
                .thenReturn(utilizator);

        UserDto rezultat = controller.schimbaStatusUtilizator(1L);

        assertEquals(utilizator, rezultat);
        assertFalse(rezultat.enabled());
        verify(service).schimbaStatusUtilizator(1L);
    }

    @Test
    void schimbaRolulUtilizatorului() {
        UserDto utilizator = new UserDto(
                1L, "user@test.com", "ADMIN", true
        );

        when(service.schimbaRolUtilizator(1L, "ADMIN"))
                .thenReturn(utilizator);

        UserDto rezultat = controller.schimbaRolUtilizator(1L, "ADMIN");

        assertEquals("ADMIN", rezultat.role());
        verify(service).schimbaRolUtilizator(1L, "ADMIN");
    }

    @Test
    void stergeUtilizatorul() {
        controller.stergeUtilizator(1L);

        verify(service).stergeUtilizator(1L);
    }

    @Test
    void returneazaStatisticileGenerale() {
        Map<String, Long> statistici = Map.of(
                "utilizatori", 5L,
                "fisiere", 10L,
                "intrari", 100L
        );

        when(service.statisticiGenerale()).thenReturn(statistici);

        Map<String, Long> rezultat = controller.statisticiGenerale();

        assertEquals(5L, rezultat.get("utilizatori"));
        assertEquals(10L, rezultat.get("fisiere"));
        assertEquals(100L, rezultat.get("intrari"));
        verify(service).statisticiGenerale();
    }
}
