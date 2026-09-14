package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.Position;
import java.math.BigDecimal;

/** Statistiques detaillees d'un membre actif (fonctionnalite G). */
public record MemberStatisticsRest(
        String memberId,
        String lastName,
        String firstName,
        Position position,
        BigDecimal dueAmount,
        BigDecimal collectedAmount,
        BigDecimal potentialUnpaidAmount,
        boolean upToDate,
        Double attendanceRate
) {
}
