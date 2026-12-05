package com.taskflow.api.config;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea un usuario inicial para poder probar el flujo de login en desarrollo.
 * Se puede desactivar con taskflow.security.bootstrap-user.enabled=false.
 */
@Component
public class BootstrapUserInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapUserInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${taskflow.security.bootstrap-user.enabled:true}")
    private boolean enabled;

    @Value("${taskflow.security.bootstrap-user.username:admin}")
    private String username;

    @Value("${taskflow.security.bootstrap-user.password:admin123}")
    private String password;

    @Value("${taskflow.security.bootstrap-user.role:ADMIN}")
    private Role role;

    public BootstrapUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || userRepository.existsByUsername(username)) {
            return;
        }

        User user = new User(
                username,
                passwordEncoder.encode(password),
                role);
        userRepository.save(user);

        log.warn("Usuario inicial '{}' creado con rol {}. Cambia estas credenciales en producción.",
                username, role);
    }
}
