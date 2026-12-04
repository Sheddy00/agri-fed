package mg.hei.prog3.agrifed.config;

import mg.hei.prog3.agrifed.model.AppUser;
import mg.hei.prog3.agrifed.model.Role;
import mg.hei.prog3.agrifed.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cree au demarrage les comptes definis par variables d'environnement
 * (ADMIN_USERNAME / ADMIN_PASSWORD, DEMO_USERNAME / DEMO_PASSWORD).
 * Aucun hash n'est ecrit a la main ; un compte existant n'est jamais modifie.
 */
@Component
public class UserBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserBootstrap.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String demoUsername;
    private final String demoPassword;

    public UserBootstrap(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                         @Value("${app.bootstrap.admin.username:}") String adminUsername,
                         @Value("${app.bootstrap.admin.password:}") String adminPassword,
                         @Value("${app.bootstrap.demo.username:}") String demoUsername,
                         @Value("${app.bootstrap.demo.password:}") String demoPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.demoUsername = demoUsername;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        create(adminUsername, adminPassword, Role.ADMIN);
        create(demoUsername, demoPassword, Role.VIEWER);
    }

    private void create(String username, String password, Role role) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return;
        }
        if (userRepository.createIfAbsent(new AppUser(username.trim(), passwordEncoder.encode(password), role))) {
            log.info("Compte {} '{}' cree", role, username.trim());
        }
    }
}
