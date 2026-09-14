package mg.hei.prog3.agrifed.dto;

import java.time.Instant;

public record ErrorRest(int status, String error, String message, Instant timestamp) {
}
