package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.model.FeeFrequency;
import mg.hei.prog3.agrifed.model.MembershipFee;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Calcul du montant du au titre des cotisations.
 *
 * Regle retenue : une occurrence de cotisation tombant a la date d couvre l'intervalle
 * [d, occurrence suivante[. Elle est due des lors que cet intervalle chevauche la periode
 * demandee ET la periode d'appartenance du membre a la collectivite.
 *
 * Exemples :
 *  - cotisation ANNUALLY eligible depuis le 01/01/2026, membre adherent le 01/04/2026 :
 *    l'occurrence 2026 couvre toute l'annee, donc elle est due (conforme a B-2 qui impose
 *    au nouvel adherent de regler l'integralite des cotisations annuelles).
 *  - cotisation MONTHLY eligible depuis le 01/04/2026, membre adherent le 01/06/2026 :
 *    les occurrences d'avril et mai ne sont pas dues.
 */
@Component
public class FeeCalculator {

    private static final int MAX_OCCURRENCES = 10_000;

    /** Nombre d'occurrences de la cotisation dues par le membre sur la periode. */
    public int occurrences(MembershipFee fee, LocalDate periodStart, LocalDate periodEnd, LocalDate joinDate) {
        if (periodStart == null || periodEnd == null || periodEnd.isBefore(periodStart)) {
            return 0;
        }
        LocalDate lowerBound = (joinDate != null && joinDate.isAfter(periodStart)) ? joinDate : periodStart;
        if (lowerBound.isAfter(periodEnd)) {
            // Le membre a adhere apres la fin de la periode demandee : il ne doit rien.
            return 0;
        }

        int count = 0;
        int guard = 0;
        LocalDate occurrence = fee.getEligibleSince();

        while (!occurrence.isAfter(periodEnd) && guard++ < MAX_OCCURRENCES) {
            LocalDate coverageEnd = nextOccurrence(fee.getFrequency(), occurrence);
            if (coverageEnd.isAfter(lowerBound)) {
                count++;
            }
            if (fee.getFrequency() == FeeFrequency.PUNCTUALLY) {
                break;
            }
            occurrence = coverageEnd;
        }
        return count;
    }

    /** Montant du par le membre au titre de cette cotisation sur la periode. */
    public BigDecimal dueAmount(MembershipFee fee, LocalDate periodStart, LocalDate periodEnd, LocalDate joinDate) {
        int times = occurrences(fee, periodStart, periodEnd, joinDate);
        if (times == 0) {
            return BigDecimal.ZERO;
        }
        return fee.getAmount().multiply(BigDecimal.valueOf(times));
    }

    private LocalDate nextOccurrence(FeeFrequency frequency, LocalDate current) {
        return switch (frequency) {
            case MONTHLY -> current.plusMonths(1);
            case ANNUALLY -> current.plusYears(1);
            case PUNCTUALLY -> current.plusDays(1);
        };
    }
}
