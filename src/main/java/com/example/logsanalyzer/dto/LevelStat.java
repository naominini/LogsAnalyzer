package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.LogLevel;

public record LevelStat(LogLevel level, long total) {
}