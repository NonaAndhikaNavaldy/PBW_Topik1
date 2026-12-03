package com.example.pbw;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.pbw.model.User;
import com.example.pbw.repository.JdbcUserRepository;

@SpringBootApplication
public class PbwApplication {
    public static void main(String[] args) {
        SpringApplication.run(PbwApplication.class, args);
    }

    @Bean
    CommandLineRunner initAdmin(JdbcUserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User(
                    0L,
                    "admin",
                    passwordEncoder.encode("admin123"), // Password wajib di-encode BCrypt
                    "Administrator",
                    "ADMIN"
                );
                userRepository.save(admin);
            }
        };
    }
}