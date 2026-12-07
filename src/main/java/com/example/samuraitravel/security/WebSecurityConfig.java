package com.example.samuraitravel.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment) throws Exception {
        boolean demo = environment.matchesProfiles("demo");
        http.authorizeHttpRequests(requests -> {
            if (demo) {
                requests.requestMatchers("/admin", "/admin/**", "/h2-console", "/h2-console/**",
                        "/signup", "/signup/**", "/stripe/webhook", "/user/edit", "/user/update").denyAll();
            } else {
                requests.requestMatchers("/reservations/demo").denyAll();
            }
            requests.requestMatchers("/css/**", "/images/**", "/js/**", "/storage/**", "/vendor/flatpickr/**", "/", "/signup/**",
                    "/houses", "/houses/{id}", "/stripe/webhook", "/houses/{id}/reviews").permitAll()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated();
        }).formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/?loggedIn")
                .failureUrl("/login?error")
                .permitAll()
        ).logout(logout -> logout.logoutSuccessUrl("/?loggedOut").permitAll());

        if (!demo) {
            http.csrf(csrf -> csrf.ignoringRequestMatchers("/stripe/webhook"));
        }
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
