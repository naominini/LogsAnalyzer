package com.example.logsanalyzer.dto;

public record FileErrorStat(
        String fileName,
        Long total
) {}