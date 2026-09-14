package mg.hei.prog3.agrifed.dto;

import java.time.LocalDate;
import java.util.List;

/** Corps de requete de POST /collectivities (fonctionnalite A). */
public record CreateCollectivityRest(
        String id,
        String city,
        String specialty,
        LocalDate creationDate,
        List<FoundingMemberRest> foundingMembers
) {
}
