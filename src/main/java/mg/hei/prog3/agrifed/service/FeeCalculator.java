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
        LocalDate first = fee.getEligibleSince();
        // Chaque occurrence est calculee depuis la date d'origine (first + k periodes) : enchainer
        // plusMonths(1) ferait deriver une cotisation du 31 vers le 28, puis le 28 de chaque mois.
        for (int k = 0; k < MAX_OCCURRENCES; k++) {
            LocalDate occurrence = occurrence(fee.getFrequency(), first, k);
            if (occurrence.isAfter(periodEnd)) {
                break;
            }
            LocalDate coverageEnd = fee.getFrequency() == FeeFrequency.PUNCTUALLY
                    ? occurrence.plusDays(1)
                    : occurrence(fee.getFrequency(), first, k + 1);
            if (coverageEnd.isAfter(lowerBound)) {
                count++;
            }
            if (fee.getFrequency() == FeeFrequency.PUNCTUALLY) {
                break;
            }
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

    private LocalDate occurrence(FeeFrequency frequency, LocalDate first, int k) {
        return switch (frequency) {
            case MONTHLY -> first.plusMonths(k);
            case ANNUALLY -> first.plusYears(k);
            case PUNCTUALLY -> first;
        };
    }
}
