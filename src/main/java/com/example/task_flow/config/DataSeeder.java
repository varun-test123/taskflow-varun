package com.example.task_flow.config;

import com.example.task_flow.entity.User;
import com.example.task_flow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Optional<User> seedUser = userRepository.findByEmail("test@example.com");
        if (seedUser.isPresent()) {
            User user = seedUser.get();
            if (!passwordEncoder.matches("password123", user.getPassword())) {
                user.setPassword(passwordEncoder.encode("password123"));
                userRepository.save(user);
                log.info("Updated seed user password hash to match 'password123'");
            } else {
                log.info("Seed user password verified correctly");
            }
        }
    }
}
