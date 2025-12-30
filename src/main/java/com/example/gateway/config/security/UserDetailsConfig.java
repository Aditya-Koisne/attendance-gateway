package com.example.gateway.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class UserDetailsConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        // ✅ Admin user - password: kosin2026
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("kosine2026"))  // ✅ CHANGED
                .roles("ADMIN")
                .build();

        // ✅ Regular user - password: kosin2026
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("kosine2026"))  // ✅ CHANGED
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}
