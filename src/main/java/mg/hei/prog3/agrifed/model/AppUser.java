package mg.hei.prog3.agrifed.model;

/** Compte de connexion a l'API (distinct des membres de la federation). */
public record AppUser(String username, String passwordHash, Role role) {
}
