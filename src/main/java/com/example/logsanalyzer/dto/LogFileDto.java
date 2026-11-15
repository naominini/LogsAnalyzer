package com.example.logsanalyzer.dto;

import com.example.logsanalyzer.entity.LogFile;

import java.time.LocalDateTime;

public record LogFileDto(Long id, String fileName, LocalDateTime uploadDate) {

    public static LogFileDto din(LogFile f) {
        return new LogFileDto(f.getId(), f.getFileName(), f.getUploadDate());
    }
}