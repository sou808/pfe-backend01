package com.pfe.carbontracker;

import com.pfe.carbontracker.model.User;
import com.pfe.carbontracker.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class CarbontrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarbontrackerApplication.class, args);
    }

    @Bean
    CommandLineRunner initAdmin(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByEmailContact("admin@carbontracker.com").isEmpty()) {
                User admin = new User();
                admin.setName("Admin");
                admin.setEmailContact("admin@carbontracker.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ADMIN");
                admin.setCompanyName("CarbonTracker");
                repo.save(admin);
                System.out.println(">>> ADMIN CREATED: admin@carbontracker.com / admin123");
            }
        };
    }
}
