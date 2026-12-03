package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ApacheLogParserTest {

    private final ApacheLogParser parser = new ApacheLogParser();

    @Test
    void parseazaLinieApache() {
        Optional<ParsedLine> rezultat = parser.parseaza(
                "192.168.1.10 - - [03/Dec/2026:14:30:00 +0200] \"GET /index.html HTTP/1.1\" 200 1024"
        );

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.INFO, rezultat.get().level());
        assertEquals(
                LocalDateTime.of(2026, 12, 3, 14, 30),
                rezultat.get().timestamp()
        );
    }

    @Test
    void codul404EsteWarn() {
        Optional<ParsedLine> rezultat = parser.parseaza(
                "192.168.1.10 - - [03/Dec/2026:14:30:00 +0200] \"GET /pagina HTTP/1.1\" 404 512"
        );

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.WARN, rezultat.get().level());
    }

    @Test
    void codul500EsteError() {
        Optional<ParsedLine> rezultat = parser.parseaza(
                "192.168.1.10 - - [03/Dec/2026:14:30:00 +0200] \"GET /error HTTP/1.1\" 500 256"
        );

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.ERROR, rezultat.get().level());
    }

    @Test
    void liniaInvalidaNuEsteParsata() {
        Optional<ParsedLine> rezultat = parser.parseaza("Aceasta nu este o linie Apache");

        assertTrue(rezultat.isEmpty());
    }
}
