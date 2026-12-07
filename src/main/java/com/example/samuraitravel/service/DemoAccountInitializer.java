package com.example.samuraitravel.service;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("local & !production & !test & !demo")
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoAccountInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final String memberPassword;
    private final String adminPassword;

    public DemoAccountInitializer(JdbcTemplate jdbc, PasswordEncoder passwordEncoder,
            @Value("${PORTFOLIO_DEMO_MEMBER_PASSWORD:}") String memberPassword,
            @Value("${PORTFOLIO_DEMO_ADMIN_PASSWORD:}") String adminPassword) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.memberPassword = memberPassword;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        validatePassword(memberPassword, "PORTFOLIO_DEMO_MEMBER_PASSWORD");
        validatePassword(adminPassword, "PORTFOLIO_DEMO_ADMIN_PASSWORD");
        if (memberPassword.equals(adminPassword)) {
            throw new IllegalArgumentException("Demo member and administrator passwords must differ.");
        }

        enableAccount("member@example.test", 1, memberPassword);
        enableAccount("admin@example.test", 2, adminPassword);
    }

    private void enableAccount(String email, int roleId, String password) {
        jdbc.update("""
                UPDATE users SET password = ?, enabled = TRUE
                WHERE email = ? AND role_id = ? AND enabled = FALSE AND password = ''
                """, passwordEncoder.encode(password), email, roleId);
    }

    private void validatePassword(String password, String variable) {
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.isBlank() || bytes < 12 || bytes > 72) {
            throw new IllegalArgumentException(variable + " must be between 12 and 72 UTF-8 bytes.");
        }
    }
}
