package com.example.cinechord.Config;

import com.example.cinechord.Entity.AppUser;
import com.example.cinechord.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${application.initializer.admin.password}")
    private String adminPassword;

    @Value("${application.initializer.admin.username}")
    private String adminUsername;

    @Value("${application.initializer.admin.email}")
    private String adminEmail;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            AppUser admin = new AppUser();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setRole("ROLE_ADMIN");

            // ƏN VACİB HİSSƏ: Şifrəni BCrypt ilə kodlayırıq
            admin.setPassword(passwordEncoder.encode(adminPassword));

            userRepository.save(admin);
            System.out.println("--- ADMIN YARADILDI: " + adminUsername + " ---");
        }
    }
}