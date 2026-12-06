package com.example.logsanalyzer.dto;

import java.time.LocalDate;

public record DailyStat(
        LocalDate data,
        Long total
) {
}