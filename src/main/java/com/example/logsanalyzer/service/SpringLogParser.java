package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.time.Clock;
import org.springframework.context.annotation.Primary;

@Component
@Primary
public class SpringLogParser implements LogParser {

    // data, nivel, restul liniei
    private static final Pattern LINIE = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}:\\d{2}(?:[.,]\\d+)?(?:Z|[+-]\\d{2}:?\\d{2})?)"
                    + "\\s+(TRACE|DEBUG|INFO|WARN|WARNING|ERROR|FATAL)\\b\\s*(.*)$");

    private final Clock clock;

    public SpringLogParser(Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<ParsedLine> parseaza(String linie) {
        Matcher m = LINIE.matcher(linie);
        if (!m.matches()) {
            return Optional.empty();
        }
        LocalDateTime timestamp = citesteData(m.group(1));
        LogLevel nivel = citesteNivel(m.group(2));
        String mesaj = curataMesaj(m.group(3));
        return Optional.of(new ParsedLine(timestamp, nivel, mesaj));
    }

    private LocalDateTime citesteData(String text) {
        String t = text.replace(',', '.').replace(' ', 'T');
        try {
            if (t.endsWith("Z") || t.matches(".*[+-]\\d{2}:?\\d{2}$")) {
                return OffsetDateTime.parse(t).toLocalDateTime();
            }
            return LocalDateTime.parse(t);
        } catch (Exception e) {
            return LocalDateTime.now(clock);
        }
    }





    private LogLevel citesteNivel(String text) {
        return switch (text) {
            case "DEBUG", "TRACE" -> LogLevel.DEBUG;
            case "INFO" -> LogLevel.INFO;
            case "WARN", "WARNING" -> LogLevel.WARN;
            case "ERROR", "FATAL" -> LogLevel.ERROR;
            default -> LogLevel.OTHER;
        };
    }

    private String curataMesaj(String rest) {
        int index = rest.indexOf(" : ");
        return index >= 0 ? rest.substring(index + 3).trim() : rest.trim();
    }
}