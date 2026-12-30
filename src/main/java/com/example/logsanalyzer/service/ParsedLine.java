package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.LogLevel;

import java.time.LocalDateTime;

public record ParsedLine(
        LocalDateTime timestamp,
        LogLevel level,
        String message,
        String originalLevel
) {
    public ParsedLine(LocalDateTime timestamp, LogLevel level, String message) {
        this(timestamp, level, message, null);
    }
}