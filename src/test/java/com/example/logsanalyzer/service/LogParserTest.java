package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LogParserTest {

    private final LogParser parser = new LogParser();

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
}