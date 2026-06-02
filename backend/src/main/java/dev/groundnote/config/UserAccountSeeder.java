package dev.groundnote.config;

import dev.groundnote.domain.AppRole;
import dev.groundnote.domain.AppUser;
import dev.groundnote.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserAccountSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserAccountSeeder.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountSeeder(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed("admin@groundnote.dev", "Alex Morgan", AppRole.ADMIN);
        seed("supervisor@groundnote.dev", "Sam Rivera", AppRole.SUPERVISOR);
        seed("inspector@groundnote.dev", "Jordan Lee", AppRole.INSPECTOR);
    }

    private void seed(String email, String fullName, AppRole role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode("demo1234"));
        user.setEnabled(true);
        userRepository.save(user);
        log.info("Seeded demo user {} ({})", email, role);
    }
}
