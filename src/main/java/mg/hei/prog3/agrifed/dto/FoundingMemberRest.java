package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.Gender;
import mg.hei.prog3.agrifed.model.Position;
import java.time.LocalDate;

/**
 * Membre fondateur declare a la creation d'une collectivite.
 * Soit on reference un membre existant de la federation via existingMemberId,
 * soit on decrit un nouveau membre (les champs d'identite sont alors obligatoires).
 */
public record FoundingMemberRest(
        String existingMemberId,
        Position position,
        String id,
        String lastName,
        String firstName,
        LocalDate birthDate,
        Gender gender,
        String address,
        String job,
        String phone,
        String email,
        LocalDate joinDate
) {
}
