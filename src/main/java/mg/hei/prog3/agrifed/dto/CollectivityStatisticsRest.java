package mg.hei.prog3.agrifed.dto;

import java.time.LocalDate;
import java.util.List;

/** Reponse de GET /collectivities/{id}/statistics. */
public record CollectivityStatisticsRest(
        String collectivityId,
        Integer number,
        String name,
        LocalDate from,
        LocalDate to,
        List<MemberStatisticsRest> members
) {
}
