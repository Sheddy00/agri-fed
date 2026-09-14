package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.AttendanceStatus;

public record AttendanceRest(
        String id,
        String activityId,
        String memberId,
        String lastName,
        String firstName,
        AttendanceStatus status,
        String reason,
        boolean visitor
) {
}
