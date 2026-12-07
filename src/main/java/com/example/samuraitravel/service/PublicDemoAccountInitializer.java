package com.example.samuraitravel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class PublicDemoAccountInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final String password;

    public PublicDemoAccountInitializer(JdbcTemplate jdbc, PasswordEncoder encoder,
            @Value("${app.demo.public-password}") String password) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.update("""
                UPDATE users SET password = ?, enabled = TRUE
                WHERE email = 'member@example.test'
                  AND role_id = (SELECT id FROM roles WHERE name = 'ROLE_GENERAL')
                  AND enabled = FALSE AND password = ''
                """, encoder.encode(password));
    }
}
