package com.suptechnology.bibliotheque;

import com.suptechnology.bibliotheque.entity.AppUser;
import com.suptechnology.bibliotheque.repository.AppUserRepository;
import com.suptechnology.bibliotheque.security.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Insère un compte administrateur lors du premier démarrage.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeAdmin(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            String username = "admin";

            if (!userRepository.existsByUsername(username)) {

                AppUser admin = new AppUser();

                admin.setUsername(username);
                admin.setPassword(
                        passwordEncoder.encode("Admin@2026")
                );
                admin.setRole(Role.ADMIN);
                admin.setEnabled(true);

                userRepository.save(admin);

                System.out.println(
                        "Compte administrateur créé : admin"
                );
            }
        };
    }
}