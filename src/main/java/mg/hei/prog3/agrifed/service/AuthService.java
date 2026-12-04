package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.exception.UnauthorizedException;
import mg.hei.prog3.agrifed.model.AppUser;
import mg.hei.prog3.agrifed.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Identifiant ou mot de passe incorrect.";

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    // Compare quand l'utilisateur n'existe pas : les deux cas d'echec prennent le meme temps.
    private final String dummyHash;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("agri-fed-timing-guard");
    }

    public AppUser authenticate(String username, String password) {
        AppUser user = userRepository.findByUsername(username).orElse(null);
        boolean matches = passwordEncoder.matches(password, user != null ? user.passwordHash() : dummyHash);
        if (user == null || !matches) {
            throw new UnauthorizedException(INVALID_CREDENTIALS);
        }
        return user;
    }
}
