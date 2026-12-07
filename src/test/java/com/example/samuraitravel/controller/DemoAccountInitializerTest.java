package com.example.samuraitravel.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.samuraitravel.repository.UserRepository;
import com.example.samuraitravel.service.DemoAccountInitializer;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DemoAccountInitializerTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    @Transactional
    void demoAccountsAreDisabledByDefaultAndInitializedOnlyOnce() {
        assertThat(context.getBeansOfType(DemoAccountInitializer.class)).isEmpty();
        assertThat(users.findByEmail("member@example.test").getEnabled()).isFalse();
        assertThat(users.findByEmail("admin@example.test").getEnabled()).isFalse();

        String memberPassword = UUID.randomUUID().toString();
        String adminPassword = UUID.randomUUID().toString();
        DefaultApplicationArguments args = new DefaultApplicationArguments(new String[0]);
        new DemoAccountInitializer(jdbc, encoder, memberPassword, adminPassword).run(args);
        new DemoAccountInitializer(jdbc, encoder, UUID.randomUUID().toString(),
                UUID.randomUUID().toString()).run(args);

        // Read the rows through JDBC to avoid JPA returning the pre-update objects.
        verifyAccount("member@example.test", memberPassword, 1);
        verifyAccount("admin@example.test", adminPassword, 2);
    }

    private void verifyAccount(String email, String password, int roleId) {
        String hash = jdbc.queryForObject("SELECT password FROM users WHERE email = ?",
                String.class, email);
        assertThat(encoder.matches(password, hash)).isTrue();
        assertThat(jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ? AND role_id = ? AND enabled = TRUE",
                Integer.class, email, roleId)).isEqualTo(1);
    }
}
