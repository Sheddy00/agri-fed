package mg.hei.prog3.agrifed.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ecriture comptable creditant (ou debitant) un compte de la collectivite.
 * Chaque Payment genere automatiquement une transaction de type CREDIT.
 */
public class FinancialTransaction {

    private String id;

    private String collectivityId;

    private String memberId;

    private String accountId;

    private String paymentId;

    private BigDecimal amount;

    private TransactionType type = TransactionType.CREDIT;

    private PaymentMethod method;

    private String label;

    private LocalDate createdAt;

    public FinancialTransaction() {
    }

    /** Montant signe : positif pour un credit, negatif pour un debit. */
    public BigDecimal getSignedAmount() {
        return type == TransactionType.DEBIT ? amount.negate() : amount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
}
