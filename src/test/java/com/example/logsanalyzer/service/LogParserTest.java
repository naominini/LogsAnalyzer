package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LogParserTest {

    private final Clock ceasFix =
            Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
    private final SpringLogParser parser = new SpringLogParser(ceasFix);

    @Test
    void parseazaLiniaSpringBoot() {
        String linie = "2026-11-15T20:21:38.557+02:00  INFO 28868 --- [LogsAnalyzer] "
                + "[  restartedMain] c.e.l.LogsAnalyzerApplication            : Started LogsAnalyzerApplication";

        Optional<ParsedLine> rezultat = parser.parseaza(linie);

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.INFO, rezultat.get().level());
        assertEquals("Started LogsAnalyzerApplication", rezultat.get().message());
        assertEquals(2026, rezultat.get().timestamp().getYear());
    }

    @Test
    void parseazaLiniaSimpla() {
        Optional<ParsedLine> rezultat = parser.parseaza("2026-11-15 10:23:45 ERROR Conexiunea a esuat");

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.ERROR, rezultat.get().level());
        assertEquals("Conexiunea a esuat", rezultat.get().message());
    }

    @Test
    void liniaFaraDataNuEsteIntrareNoua() {
        assertTrue(parser.parseaza("    at com.example.Main.run(Main.java:42)").isEmpty());
    }

    @Test
    void dataInvalidaFolosesteCeasul() {
        Optional<ParsedLine> rezultat = parser.parseaza("2026-13-45 10:00:00 INFO Data imposibila");

        assertTrue(rezultat.isPresent());
        assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0, 0), rezultat.get().timestamp());
    }

    @Test
    void pastreazaNivelulOriginalPentruNivelNecunoscut() {
        Optional<ParsedLine> rezultat =
                parser.parseaza("2026-11-15 10:23:45 NOTICE Mesaj de monitorizare");

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.OTHER, rezultat.get().level());
        assertEquals("NOTICE", rezultat.get().originalLevel());
        assertEquals("Mesaj de monitorizare", rezultat.get().message());
    }

    @Test
    void pastreazaNivelulOriginalPentruNivelCunoscut() {
        Optional<ParsedLine> rezultat =
                parser.parseaza("2026-11-15 10:23:45 ERROR Conexiunea a esuat");

        assertTrue(rezultat.isPresent());
        assertEquals(LogLevel.ERROR, rezultat.get().level());
        assertEquals("ERROR", rezultat.get().originalLevel());
    }
}