package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.Gender;
import java.time.LocalDate;
import java.util.List;

/** Corps de requete de POST /members (fonctionnalite B-2). */
public record CreateMemberRest(
        String id,
        String collectivityId,
        String lastName,
        String firstName,
        LocalDate birthDate,
        Gender gender,
        String address,
        String job,
        String phone,
        String email,
        LocalDate joinDate,
        List<SponsorRest> sponsors,
        List<CreatePaymentRest> payments
) {
}
