package com.fis.fis_backend.seeder;

import com.fis.fis_backend.entity.Role;
import com.fis.fis_backend.entity.User;
import com.fis.fis_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@fis.com")) {
            User owner = new User();
            owner.setEmail("admin@fis.com");
            owner.setPasswordHash(passwordEncoder.encode("admin123"));
            owner.setFullName("System Admin");
            owner.setRole(Role.ROLE_OWNER);
            owner.setIsActive(true);

            userRepository.save(owner);
            logger.info("Seeded default owner user: admin@fis.com / admin123");
        }
    }
}
