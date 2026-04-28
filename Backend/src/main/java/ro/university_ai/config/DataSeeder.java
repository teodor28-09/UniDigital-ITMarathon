package ro.university_ai.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ro.university_ai.model.entity.User;
import ro.university_ai.model.enums.Role;
import ro.university_ai.repository.UserRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    @Override
    public void run(ApplicationArguments args) {
        String email = appProperties.getAdmin().getEmail();

        if (userRepository.existsByEmail(email)) {
            log.info("Admin account already exists, skipping seed.");
            return;
        }

        User admin = User.builder()
                .email(email)
                .password(passwordEncoder.encode(appProperties.getAdmin().getPassword()))
                .firstName("Admin")
                .lastName("UniDigital")
                .role(Role.ADMIN)
                .isActive(true)
                .build();

        userRepository.save(admin);
        log.info("Admin account created with email={}", email);
    }
}

