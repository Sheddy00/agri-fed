-- Comptes de l'application pour l'authentification JWT (mots de passe haches en BCrypt).
CREATE TABLE app_user (
    username      VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20) NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
