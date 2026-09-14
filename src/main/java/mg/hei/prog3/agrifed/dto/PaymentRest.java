package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRest(
        String id,
        String memberId,
        String collectivityId,
        String accountId,
        BigDecimal amount,
        PaymentMethod method,
        LocalDate paymentDate
) {
}
