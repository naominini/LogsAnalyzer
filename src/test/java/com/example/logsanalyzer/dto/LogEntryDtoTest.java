package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.LogEntry;
import com.example.logsanalyzer.entity.LogFile;
import com.example.logsanalyzer.entity.LogLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class LogEntryDtoTest {

    @Test
    void transformaLogEntryInDtoCuNivelulOriginal() {
        LocalDateTime timestamp =
                LocalDateTime.of(2026, 11, 15, 10, 23, 45);

        LogFile fisier = new LogFile("test.log");

        LogEntry intrare = new LogEntry(
                timestamp,
                LogLevel.OTHER,
                "Mesaj de monitorizare",
                "NOTICE",
                fisier
        );

        LogEntryDto dto = LogEntryDto.din(intrare);

        assertEquals(timestamp, dto.timestamp());
        assertEquals(LogLevel.OTHER, dto.level());
        assertEquals("NOTICE", dto.originalLevel());
        assertEquals("Mesaj de monitorizare", dto.message());
    }

    @Test
    void transformaLogEntryFaraNivelOriginal() {
        LocalDateTime timestamp =
                LocalDateTime.of(2026, 11, 15, 10, 23, 45);

        LogFile fisier = new LogFile("test.log");

        LogEntry intrare = new LogEntry(
                timestamp,
                LogLevel.ERROR,
                "Conexiunea a esuat",
                fisier
        );

        LogEntryDto dto = LogEntryDto.din(intrare);

        assertEquals(LogLevel.ERROR, dto.level());
        assertNull(dto.originalLevel());
    }
}