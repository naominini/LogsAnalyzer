package com.example.logsanalyzer.dto;

public record LoginResponse(
        String token,
        String email,
        String role
) {
}