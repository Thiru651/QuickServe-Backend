package com.quickserve;

import com.quickserve.entity.Role;
import com.quickserve.entity.User;
import com.quickserve.repository.RoleRepository;
import com.quickserve.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, RoleRepository roleRepository) {
        return args -> {
            if (!userRepository.existsByEmail("admin@quickserve.com")) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                        .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

                User admin = new User();
                admin.setFirstName("Super");
                admin.setLastName("Admin");
                admin.setEmail("admin@quickserve.com");
                admin.setPhone("9876543210");
                admin.setPassword(new BCryptPasswordEncoder().encode("admin123"));
                admin.setRole(adminRole);
                admin.setIsActive(true);
                admin.setIsVerified(true);
                
                userRepository.save(admin);
                System.out.println("Default Admin account created (admin@quickserve.com / admin123)");
            }
        };
    }
}
