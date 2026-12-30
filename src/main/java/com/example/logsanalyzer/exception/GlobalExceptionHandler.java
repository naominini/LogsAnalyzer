package com.example.logsanalyzer.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResursaNegasitaException.class)
    public ProblemDetail trateazaResursaNegasita(ResursaNegasitaException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problem.setTitle("Resursa nu a fost găsită");
        problem.setType(URI.create("about:blank"));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail trateazaValidarea(MethodArgumentNotValidException ex) {
        String erori = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                erori
        );
        problem.setTitle("Date invalide");
        problem.setType(URI.create("about:blank"));
        return problem;
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail trateazaStatus(ResponseStatusException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                ex.getStatusCode(),
                ex.getReason() != null ? ex.getReason() : "A apărut o eroare."
        );
        problem.setTitle("Eroare la procesarea cererii");
        problem.setType(URI.create("about:blank"));
        return problem;
    }
}