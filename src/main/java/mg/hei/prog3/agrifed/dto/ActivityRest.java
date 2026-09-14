package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.ActivityType;
import mg.hei.prog3.agrifed.model.Position;
import java.time.LocalDate;

public record ActivityRest(
        String id,
        String collectivityId,
        String label,
        ActivityType type,
        LocalDate date,
        boolean attendanceMandatory,
        Position targetPosition
) {
}
