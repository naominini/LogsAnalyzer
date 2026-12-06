package com.example.logsanalyzer.dto;

import java.time.LocalDate;

public record DailyLevelStat(
        LocalDate data,
        String level,
        Long total
) {}