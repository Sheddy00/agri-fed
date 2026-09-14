package mg.hei.prog3.agrifed.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Cotisation d'une collectivite : periodique (MONTHLY/ANNUALLY) ou ponctuelle (PUNCTUALLY). */
public class MembershipFee {

    private String id;

    private String collectivityId;

    private String label;

    private FeeStatus status = FeeStatus.ACTIVE;

    private FeeFrequency frequency;

    private LocalDate eligibleSince;

    private BigDecimal amount;

    public MembershipFee() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public FeeStatus getStatus() { return status; }
    public void setStatus(FeeStatus status) { this.status = status; }

    public FeeFrequency getFrequency() { return frequency; }
    public void setFrequency(FeeFrequency frequency) { this.frequency = frequency; }

    public LocalDate getEligibleSince() { return eligibleSince; }
    public void setEligibleSince(LocalDate eligibleSince) { this.eligibleSince = eligibleSince; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
