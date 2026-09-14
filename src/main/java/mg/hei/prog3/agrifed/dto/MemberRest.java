package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.Gender;
import mg.hei.prog3.agrifed.model.MembershipStatus;
import mg.hei.prog3.agrifed.model.Position;
import java.time.LocalDate;

public record MemberRest(
        String id,
        String lastName,
        String firstName,
        LocalDate birthDate,
        Gender gender,
        String address,
        String job,
        String phone,
        String email,
        String collectivityId,
        Position position,
        LocalDate joinDate,
        MembershipStatus status
) {
}
