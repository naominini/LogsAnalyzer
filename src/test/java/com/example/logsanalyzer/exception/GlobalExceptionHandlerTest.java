package com.example.logsanalyzer.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void resursaNegasitaReturneazaNotFound() {
        ResursaNegasitaException ex =
                new ResursaNegasitaException("Fișierul nu există.");

        ProblemDetail rezultat = handler.trateazaResursaNegasita(ex);

        assertEquals(HttpStatus.NOT_FOUND.value(), rezultat.getStatus());
        assertEquals("Resursa nu a fost găsită", rezultat.getTitle());
        assertEquals("Fișierul nu există.", rezultat.getDetail());
    }

    @Test
    void responseStatusExceptionPastreazaStatusul() {
        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email sau parola incorecta."
        );

        ProblemDetail rezultat = handler.trateazaStatus(ex);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), rezultat.getStatus());
        assertEquals("Email sau parola incorecta.", rezultat.getDetail());
    }

    @Test
    void responseStatusExceptionFaraMotivFolosesteMesajImplicit() {
        ResponseStatusException ex =
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);

        ProblemDetail rezultat = handler.trateazaStatus(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), rezultat.getStatus());
        assertEquals("A apărut o eroare.", rezultat.getDetail());
    }
    @Test
    void validareReturneazaBadRequestCuDetalii() throws Exception {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "registerRequest");

        bindingResult.addError(new FieldError(
                "registerRequest",
                "email",
                "Adresa de email nu este validă."
        ));

        Method metoda = TestController.class.getMethod("test");
        MethodParameter parameter = new MethodParameter(metoda, -1);

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ProblemDetail rezultat = handler.trateazaValidarea(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), rezultat.getStatus());
        assertEquals("Date invalide", rezultat.getTitle());
        assertTrue(rezultat.getDetail().contains("email"));
        assertTrue(rezultat.getDetail().contains("Adresa de email nu este validă."));
    }

    static class TestController {
        public void test() {}
    }
}