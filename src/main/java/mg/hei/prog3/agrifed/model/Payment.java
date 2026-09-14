package mg.hei.prog3.agrifed.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Paiement effectue par un membre au profit d'une collectivite. */
public class Payment {

    private String id;

    private String memberId;

    private String collectivityId;

    private String accountId;

    private BigDecimal amount;

    private PaymentMethod method;

    private LocalDate paymentDate;

    public Payment() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
}
