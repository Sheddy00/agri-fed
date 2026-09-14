package mg.hei.prog3.agrifed.dto;

import mg.hei.prog3.agrifed.model.AccountType;
import mg.hei.prog3.agrifed.model.BankName;
import mg.hei.prog3.agrifed.model.MobileProvider;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialAccountRest(
        String id,
        String collectivityId,
        AccountType type,
        String holderName,
        MobileProvider provider,
        String phoneNumber,
        BankName bankName,
        String accountNumber,
        BigDecimal balance,
        LocalDate at
) {
}
