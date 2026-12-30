
package com.example.logsanalyzer;

import com.example.logsanalyzer.entity.User;
import com.example.logsanalyzer.entity.UserRole;
import com.example.logsanalyzer.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.flyway.baseline-on-migrate=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class UserRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("logs_test")
                    .withUsername("testuser")
                    .withPassword("testpass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void salveazaSiGasesteUtilizatorDupaEmail() {
        User user = new User(
                "testcontainers@example.com",
                "parolaTest123",
                UserRole.USER
        );

        userRepository.saveAndFlush(user);

        var rezultat = userRepository.findByEmail("testcontainers@example.com");

        assertTrue(rezultat.isPresent());
        assertEquals("testcontainers@example.com", rezultat.get().getEmail());
        assertEquals(UserRole.USER, rezultat.get().getRole());
    }

    @Test
    void verificaExistentaEmailului() {
        User user = new User(
                "existenta@example.com",
                "parolaTest123",
                UserRole.USER
        );

        userRepository.saveAndFlush(user);

        assertTrue(userRepository.existsByEmail("existenta@example.com"));
        assertFalse(userRepository.existsByEmail("inexistent@example.com"));
    }
}
