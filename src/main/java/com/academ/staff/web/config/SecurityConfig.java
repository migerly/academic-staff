package com.academ.staff.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {


    @Bean
    public UserDetailsService userDetailsService() {
        var admin = User.withUsername("admin")
                .password("admin123")
                .roles("ADMIN")
                .build();

        var user = User.withUsername("user")
                .password("user123")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/css/**", "/js/**", "/images/**", "/login", "/access-denied").permitAll()

                        .requestMatchers("/scientists/export").hasAnyRole("ADMIN", "USER")

                        .requestMatchers(
                                "/scientists/create",
                                "/scientists/*/edit",
                                "/scientists/*/delete",
                                "/scientists/*/degrees/add",
                                "/scientists/*/degrees/*/edit",
                                "/scientists/*/degrees/*/delete",

                                "/scientists/*/titles/add",
                                "/scientists/*/titles/*/edit",
                                "/scientists/*/titles/*/delete",
                                "/scientists/import",
                                "/scientists/export",

                                "/faculties/create",
                                "/faculties/*/edit",
                                "/faculties/*/delete",

                                "/departments/create",
                                "/departments/*/edit",
                                "/departments/*/delete",

                                "/degree-types/create",
                                "/degree-types/*/edit",
                                "/degree-types/*/delete",

                                "/title-types/create",
                                "/title-types/*/edit",
                                "/title-types/*/delete",

                                "/scientific-fields/create",
                                "/scientific-fields/*/edit",
                                "/scientific-fields/*/delete",

                                "/scientists/*/degrees/add",
                                "/scientists/*/titles/add"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}