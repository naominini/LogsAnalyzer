
package com.example.logsanalyzer.service;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @InjectMocks
    private JwtService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "user@test.com",
                "parolaCriptata",
                UserRole.USER
        );
    }

    private Jwt tokenTest() {
        return Jwt.withTokenValue("token-test")
                .header("alg", "HS256")
                .claim("sub", "user@test.com")
                .build();
    }

    @Test
    void genereazaTokenJwt() {
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(tokenTest());

        String rezultat = service.genereazaToken(user);

        assertEquals("token-test", rezultat);
        verify(jwtEncoder).encode(any(JwtEncoderParameters.class));
    }

    @Test
    void includeEmailulSiRolulInClaims() {
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(tokenTest());

        service.genereazaToken(user);

        verify(jwtEncoder).encode(argThat(parametri -> {
            var claims = parametri.getClaims().getClaims();

            return "user@test.com".equals(claims.get("sub"))
                    && "user@test.com".equals(claims.get("email"))
                    && "USER".equals(claims.get("role"))
                    && "LogsAnalyzer".equals(claims.get("iss"));
        }));
    }

    @Test
    void seteazaExpirareaTokenuluiLaOOra() {
        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(tokenTest());

        Instant inainte = Instant.now();

        service.genereazaToken(user);

        Instant dupa = Instant.now();

        verify(jwtEncoder).encode(argThat(parametri -> {
            Instant emis = parametri.getClaims().getIssuedAt();
            Instant expira = parametri.getClaims().getExpiresAt();

            return emis != null
                    && expira != null
                    && !emis.isBefore(inainte)
                    && !emis.isAfter(dupa)
                    && ChronoUnit.SECONDS.between(emis, expira) == 3600;
        }));
    }
}
