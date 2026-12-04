package com.example.logsanalyzer.dto;

import java.util.List;

public record UserStatisticsDto(
        long fisiere,
        long intrari,
        List<LevelStat> distributie
) {
}