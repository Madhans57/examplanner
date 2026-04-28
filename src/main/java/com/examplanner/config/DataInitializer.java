package com.examplanner.config;

import com.examplanner.entity.Role;
import com.examplanner.entity.User;
import com.examplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            jdbcTemplate.execute("CREATE INDEX idx_hall_id ON exam_schedules (hall_id)");
        } catch (Exception e) {
            log.info("Index idx_hall_id might already exist.");
        }
        try {
            jdbcTemplate.execute("ALTER TABLE exam_schedules DROP INDEX uk_hall_date_session");
            log.info("Successfully dropped uk_hall_date_session!");
        } catch (Exception e) {
            log.info("Failed or already dropped uk_hall_date_session.");
        }

        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .email("admin@examplanner.com")
                    .role(Role.ROLE_ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("Built-in admin user created successfully.");
        } else {
            log.info("Built-in admin user already exists.");
        }
    }
}
