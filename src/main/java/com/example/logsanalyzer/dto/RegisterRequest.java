package com.example.logsanalyzer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Emailul este obligatoriu.")
        @Email(message = "Adresa de email nu este validă.")
        String email,

        @NotBlank(message = "Parola este obligatorie.")
        @Size(min = 8, max = 72, message = "Parola trebuie să aibă între 8 și 72 de caractere.")
        String password
) {
}