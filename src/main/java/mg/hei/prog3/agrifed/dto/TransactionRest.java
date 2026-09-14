package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.PaymentMethod;
import mg.hei.prog3.agrifed.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRest(
        String id,
        String collectivityId,
        String memberId,
        String accountId,
        BigDecimal amount,
        TransactionType type,
        PaymentMethod method,
        String label,
        LocalDate createdAt
) {
}
