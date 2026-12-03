package com.example.logsanalyzer.dto;

public record RegisterRequest(
        String email,
        String password
) {
}