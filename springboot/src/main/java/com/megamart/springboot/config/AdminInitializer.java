package com.megamart.springboot.config;

import com.megamart.springboot.entity.Role;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String adminEmail = "admin@specialmegamart.com";

            // Don't create another admin if it already exists
            if (userRepository.findByEmail(adminEmail).isPresent()) {
                return;
            }

            User admin = new User();

            admin.setFullName("MegaMart Admin");
            admin.setEmail(adminEmail);
            admin.setPhone("09999999999");
            admin.setPassword(
                    passwordEncoder.encode("Admin@123")
            );
            admin.setAddress("MegaMart Administration");

            admin.setRole(Role.ADMIN);

            admin.setEmailVerified(true);
            admin.setAccountLocked(false);
            admin.setFailedAttempts(0);

            userRepository.save(admin);

            System.out.println(
                    "========================================"
            );
            System.out.println(
                    "MEGAMART ADMIN ACCOUNT CREATED"
            );
            System.out.println(
                    "Email: admin@megamart.com"
            );
            System.out.println(
                    "Password: Admin@123"
            );
            System.out.println(
                    "Role: ADMIN"
            );
            System.out.println(
                    "========================================"
            );
        };
    }
}