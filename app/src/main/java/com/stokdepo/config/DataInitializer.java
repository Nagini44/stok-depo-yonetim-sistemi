package com.stokdepo.config;

import com.stokdepo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner ensureDemoPasswords(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            userRepository.findByEmail("admin@stokdepo.com").ifPresent(admin -> {
                if (!passwordEncoder.matches("admin123", admin.getPassword())) {
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    userRepository.save(admin);
                }
            });
            userRepository.findByEmail("personel@stokdepo.com").ifPresent(staff -> {
                if (!passwordEncoder.matches("staff123", staff.getPassword())) {
                    staff.setPassword(passwordEncoder.encode("staff123"));
                    userRepository.save(staff);
                }
            });
        };
    }
}
