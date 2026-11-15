package com.example.logsanalyzer.repository;

import com.example.logsanalyzer.entity.LogLevel;

public interface LevelCount {

    LogLevel getLevel();

    Long getTotal();
}