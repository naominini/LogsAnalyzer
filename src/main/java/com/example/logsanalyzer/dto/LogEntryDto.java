package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.LogEntry;
import com.example.logsanalyzer.entity.LogLevel;

import java.time.LocalDateTime;

public record LogEntryDto(
        Long id,
        LocalDateTime timestamp,
        LogLevel level,
        String message,
        String originalLevel
) {

    public static LogEntryDto din(LogEntry e) {
        return new LogEntryDto(
                e.getId(),
                e.getTimestamp(),
                e.getLevel(),
                e.getMessage(),
                e.getOriginalLevel()
        );
    }
}