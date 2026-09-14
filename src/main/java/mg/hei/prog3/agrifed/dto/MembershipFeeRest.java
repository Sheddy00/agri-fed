package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.FeeFrequency;
import mg.hei.prog3.agrifed.model.FeeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipFeeRest(
        String id,
        String collectivityId,
        String label,
        FeeStatus status,
        FeeFrequency frequency,
        LocalDate eligibleSince,
        BigDecimal amount
) {
}
