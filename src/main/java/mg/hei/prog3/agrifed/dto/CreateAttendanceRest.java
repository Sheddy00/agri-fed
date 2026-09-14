package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.AttendanceStatus;

public record CreateAttendanceRest(String memberId, AttendanceStatus status, String reason) {
}
