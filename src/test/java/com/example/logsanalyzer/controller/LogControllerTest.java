
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.LogLevel;
import com.example.logsanalyzer.service.LogFileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import com.example.logsanalyzer.service.ProgressService;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogControllerTest {

    @Mock
    private LogFileService service;

    @Mock
    private ProgressService progressService;

    @InjectMocks
    private LogController controller;

    @Test
    void incarcaFisier() throws Exception {
        LogFile fisier = mock(LogFile.class);

        when(fisier.getId()).thenReturn(1L);
        when(fisier.getFileName()).thenReturn("test.log");

        when(service.proceseaza(
                eq("test.log"),
                any(),
                eq("spring"),
                eq("test-progress-id"),
                eq((long) "test log content".getBytes().length)
        )).thenReturn(fisier);
        when(service.numarIntrari(1L)).thenReturn(3L);

        MultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.log",
                "text/plain",
                "test log content".getBytes()
        );

        var rezultat = controller.upload(multipartFile, "test-progress-id");

        assertNotNull(rezultat);
        verify(service).proceseaza(
                eq("test.log"),
                any(),
                eq("spring"),
                eq("test-progress-id"),
                eq(16L)
        );
        verify(service).numarIntrari(1L);
    }

    @Test
    void returneazaListaFisierelor() {
        when(service.toateFisierele()).thenReturn(List.of());

        var rezultat = controller.lista();

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(service).toateFisierele();
    }

    @Test
    void returneazaIntrariFaraFiltru() {
        when(service.intrari(eq(1L), isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());

        var rezultat = controller.intrari(1L, null, 0, 20);

        assertNotNull(rezultat);
        assertEquals(0, rezultat.getTotalElements());

        verify(service).intrari(eq(1L), isNull(), any(Pageable.class));
    }

    @Test
    void returneazaIntrariFiltrateDupaNivel() {
        when(service.intrari(eq(1L), eq(LogLevel.ERROR), any(Pageable.class)))
                .thenReturn(Page.empty());

        var rezultat = controller.intrari(1L, LogLevel.ERROR, 0, 10);

        assertNotNull(rezultat);
        assertEquals(0, rezultat.getTotalElements());

        verify(service).intrari(
                eq(1L),
                eq(LogLevel.ERROR),
                any(Pageable.class)
        );
    }

    @Test
    void returneazaStatisticileFisierului() {
        when(service.statistici(1L)).thenReturn(List.of());

        var rezultat = controller.statistici(1L);

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(service).statistici(1L);
    }

    @Test
    void returneazaStatisticileUtilizatorului() {
        var rezultat = controller.statisticiUtilizator();

        verify(service).statisticiUtilizator();
    }

    @Test
    void returneazaStatisticileZilnice() {
        when(service.statisticiZilnice()).thenReturn(List.of());

        var rezultat = controller.statisticiZilnice();

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(service).statisticiZilnice();
    }

    @Test
    void returneazaStatisticileZilnicePeNivel() {
        when(service.statisticiZilnicePeNivel()).thenReturn(List.of());

        var rezultat = controller.statisticiZilnicePeNivel();

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(service).statisticiZilnicePeNivel();
    }

    @Test
    void returneazaErorilePeFisiere() {
        when(service.statisticiEroriPeFisiere()).thenReturn(List.of());

        var rezultat = controller.statisticiEroriPeFisiere();

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
        verify(service).statisticiEroriPeFisiere();
    }
}
