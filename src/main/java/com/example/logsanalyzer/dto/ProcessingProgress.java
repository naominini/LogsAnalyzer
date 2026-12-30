package com.example.logsanalyzer.dto;

public record ProcessingProgress(
        String status,
        int progress,
        String message
) {}