package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePaymentRest(
        String id,
        BigDecimal amount,
        String accountId,
        PaymentMethod method,
        LocalDate paymentDate
) {
}
