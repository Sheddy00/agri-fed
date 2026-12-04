package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.AppUser;
import mg.hei.prog3.agrifed.model.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AppUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<AppUser> findByUsername(String username) {
        return jdbcTemplate.query(
                        "SELECT username, password_hash, role FROM app_user WHERE username = ?",
                        (rs, rowNum) -> new AppUser(rs.getString("username"), rs.getString("password_hash"),
                                Role.valueOf(rs.getString("role"))),
                        username)
                .stream().findFirst();
    }

    /** Cree le compte s'il n'existe pas ; un compte existant n'est jamais modifie. */
    public boolean createIfAbsent(AppUser user) {
        return jdbcTemplate.update(
                "INSERT INTO app_user (username, password_hash, role) VALUES (?, ?, ?) ON CONFLICT (username) DO NOTHING",
                user.username(), user.passwordHash(), user.role().name()) > 0;
    }
}
