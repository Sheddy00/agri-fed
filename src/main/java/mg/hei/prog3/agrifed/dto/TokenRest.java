package mg.hei.prog3.agrifed.dto;

import java.time.Instant;

public record TokenRest(String accessToken, String tokenType, long expiresIn, Instant expiresAt, UserRest user) {
}
