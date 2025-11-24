package com.example.cinechord.Config;

import com.example.cinechord.Entity.AppUser;
import com.example.cinechord.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    public void run(String... args) throws Exception {

        // Bu kod yalnız bazada heç bir user yoxdursa işləyəcək
        if (userRepository.count() == 0) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setEmail("admin@cinechord.com");
            admin.setRole("ROLE_ADMIN");

            // Şifrəni BCrypt ilə HASH edib bazaya yazırıq
            admin.setPassword(passwordEncoder.encode("admin123"));

            userRepository.save(admin);
            System.out.println("--- DEFAULT ADMIN YARADILDI: admin / admin123 ---");
        }

    }
}