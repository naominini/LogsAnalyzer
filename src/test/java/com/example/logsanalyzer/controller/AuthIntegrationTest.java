
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.config.SecurityConfig;
import com.example.logsanalyzer.dto.LoginResponse;
import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.service.AuthService;
import com.example.logsanalyzer.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void inregistrareReturneazaCreated() throws Exception {
        User user = mock(User.class);
        when(user.getEmail()).thenReturn("test@example.com");

        when(userService.inregistreaza("test@example.com", "parola123"))
                .thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "parola123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "Cont creat cu succes pentru test@example.com"
                ));

        verify(userService).inregistreaza("test@example.com", "parola123");
    }

    @Test
    void autentificareReturneazaTokenulSiDateleUtilizatorului() throws Exception {
        when(authService.autentifica(any()))
                .thenReturn(new LoginResponse(
                        "token-test",
                        "test@example.com",
                        "USER"
                ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "parola123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-test"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).autentifica(any());
    }

    @Test
    void autentificareCuDateIncorecteReturneazaUnauthorized() throws Exception {
        when(authService.autentifica(any()))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email sau parola incorecta."
                ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "gresita"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        verify(authService).autentifica(any());
    }
    @Test
    void inregistrareCuEmailInvalidReturneazaBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "email-invalid",
                                "password": "parola123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void inregistrareFaraParolaReturneazaBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "test@example.com",
                                "password": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void inregistrareCuParolaPreaScurtaReturneazaBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "test@example.com",
                                "password": "123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void autentificareCuEmailInvalidReturneazaBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "email-invalid",
                                "password": "parola123"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void autentificareFaraDateReturneazaBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "",
                                "password": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}
