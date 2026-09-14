package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.ActivityType;
import mg.hei.prog3.agrifed.model.Position;
import java.time.LocalDate;

public record CreateActivityRest(
        String id,
        String label,
        ActivityType type,
        LocalDate date,
        Boolean attendanceMandatory,
        Position targetPosition
) {
}
