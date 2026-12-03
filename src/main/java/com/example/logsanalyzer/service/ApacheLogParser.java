
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component("apache")
public class ApacheLogParser implements LogParser {

    private static final Pattern LINIE = Pattern.compile(
            "^(\\S+) \\S+ \\S+ \\[([^\\]]+)\\] \"([^\"]*)\" (\\d{3}) (\\S+)$"
    );

    private static final DateTimeFormatter FORMAT_DATA =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", java.util.Locale.ENGLISH);

    @Override
    public Optional<ParsedLine> parseaza(String linie) {
        Matcher m = LINIE.matcher(linie);

        if (!m.matches()) {
            return Optional.empty();
        }

        try {
            LocalDateTime timestamp = OffsetDateTime.parse(
                    m.group(2),
                    FORMAT_DATA
            ).toLocalDateTime();

            int cod = Integer.parseInt(m.group(4));

            LogLevel nivel;
            if (cod >= 500) {
                nivel = LogLevel.ERROR;
            } else if (cod >= 400) {
                nivel = LogLevel.WARN;
            } else {
                nivel = LogLevel.INFO;
            }

            String mesaj = m.group(3) + " - HTTP " + cod
                    + " - IP " + m.group(1)
                    + " - Bytes " + m.group(5);

            return Optional.of(new ParsedLine(timestamp, nivel, mesaj));

        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
