package mg.hei.prog3.agrifed.service;

import mg.hei.prog3.agrifed.model.FeeFrequency;
import mg.hei.prog3.agrifed.model.MembershipFee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    private static MembershipFee fee(FeeFrequency frequency, LocalDate eligibleSince, long amount) {
        MembershipFee fee = new MembershipFee();
        fee.setFrequency(frequency);
        fee.setEligibleSince(eligibleSince);
        fee.setAmount(BigDecimal.valueOf(amount));
        return fee;
    }

    private static LocalDate d(String iso) {
        return LocalDate.parse(iso);
    }

    @Test
    void monthly_fee_counts_one_occurrence_per_month() {
        MembershipFee monthly = fee(FeeFrequency.MONTHLY, d("2026-01-01"), 5_000);
        assertEquals(5, calculator.occurrences(monthly, d("2026-01-01"), d("2026-05-31"), d("2026-01-01")));
        assertEquals(BigDecimal.valueOf(25_000), calculator.dueAmount(monthly, d("2026-01-01"), d("2026-05-31"), d("2026-01-01")));
    }

    @Test
    void monthly_fee_on_the_31st_does_not_drift_to_the_28th() {
        // 31/01, 28/02, 31/03, 30/04, 31/05 : 5 occurrences, dont celle du 31 mai.
        MembershipFee endOfMonth = fee(FeeFrequency.MONTHLY, d("2026-01-31"), 1_000);
        assertEquals(5, calculator.occurrences(endOfMonth, d("2026-01-01"), d("2026-05-31"), null));
        // Fin de periode au 30 mai : l'occurrence du 31 mai n'est pas encore tombee.
        assertEquals(4, calculator.occurrences(endOfMonth, d("2026-01-01"), d("2026-05-30"), null));
    }

    @Test
    void monthly_occurrences_before_joining_are_not_due() {
        MembershipFee monthly = fee(FeeFrequency.MONTHLY, d("2026-04-01"), 5_000);
        // Adhesion le 01/06 : avril et mai ne sont pas dus, juin l'est.
        assertEquals(1, calculator.occurrences(monthly, d("2026-01-01"), d("2026-06-30"), d("2026-06-01")));
    }

    @Test
    void annual_fee_is_fully_due_for_a_member_joining_during_the_year() {
        MembershipFee annual = fee(FeeFrequency.ANNUALLY, d("2026-01-01"), 200_000);
        assertEquals(1, calculator.occurrences(annual, d("2026-01-01"), d("2026-12-31"), d("2026-04-01")));
    }

    @Test
    void punctual_fee_is_due_once_only_if_it_falls_after_joining() {
        MembershipFee punctual = fee(FeeFrequency.PUNCTUALLY, d("2026-04-30"), 20_000);
        assertEquals(1, calculator.occurrences(punctual, d("2026-01-01"), d("2026-12-31"), d("2026-01-01")));
        assertEquals(0, calculator.occurrences(punctual, d("2026-01-01"), d("2026-12-31"), d("2026-06-01")));
    }

    @Test
    void nothing_is_due_for_an_empty_or_reversed_period() {
        MembershipFee monthly = fee(FeeFrequency.MONTHLY, d("2026-01-01"), 5_000);
        assertEquals(0, calculator.occurrences(monthly, d("2026-05-01"), d("2026-04-01"), null));
        assertEquals(0, calculator.occurrences(monthly, d("2026-01-01"), d("2026-03-31"), d("2026-04-15")));
        assertEquals(BigDecimal.ZERO, calculator.dueAmount(monthly, d("2026-01-01"), d("2026-03-31"), d("2026-04-15")));
    }
}
