package com.example.logsanalyzer.dto;

public record LoginRequest(
        String email,
        String password
) {
}