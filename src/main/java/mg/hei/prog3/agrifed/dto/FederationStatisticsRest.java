package mg.hei.prog3.agrifed.dto;

import java.time.LocalDate;

/** Une ligne de GET /collectivities/statistics (fonctionnalite H). */
public record FederationStatisticsRest(
        String collectivityId,
        Integer number,
        String name,
        LocalDate from,
        LocalDate to,
        long activeMembersCount,
        long upToDateMembersCount,
        Double upToDateMembersPercentage,
        long newMembersCount,
        Double globalAttendanceRate
) {
}
