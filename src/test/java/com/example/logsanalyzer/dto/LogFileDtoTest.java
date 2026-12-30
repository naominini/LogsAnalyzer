package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.LogFile;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LogFileDtoTest {

    @Test
    void convertesteLogFileInDto() {
        LogFile fisier = mock(LogFile.class);

        LocalDateTime data = LocalDateTime.of(2026, 12, 30, 10, 30);

        when(fisier.getId()).thenReturn(1L);
        when(fisier.getFileName()).thenReturn("test.log");
        when(fisier.getUploadDate()).thenReturn(data);

        LogFileDto rezultat = LogFileDto.din(fisier);

        assertEquals(1L, rezultat.id());
        assertEquals("test.log", rezultat.fileName());
        assertEquals(data, rezultat.uploadDate());
    }

    @Test
    void convertesteCorectValorileNule() {
        LogFile fisier = mock(LogFile.class);

        when(fisier.getFileName()).thenReturn(null);
        when(fisier.getUploadDate()).thenReturn(null);

        LogFileDto rezultat = LogFileDto.din(fisier);

        assertNull(rezultat.fileName());
        assertNull(rezultat.uploadDate());
    }
}