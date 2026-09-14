package mg.hei.prog3.agrifed.model;

import java.math.BigDecimal;

/**
 * Compte financier d'une collectivite : CASH (un seul par collectivite),
 * BANK (RIB de 23 chiffres) ou MOBILE_MONEY (numero unique).
 */
public class FinancialAccount {

    private String id;

    private String collectivityId;

    private AccountType type;

    private BigDecimal initialBalance = BigDecimal.ZERO;

    private String holderName;

    /* --- MOBILE_MONEY --- */
    private MobileProvider provider;

    private String phoneNumber;

    /* --- BANK --- */
    private BankName bankName;

    private String bankCode;

    private String branchCode;

    private String accountNumber;

    private String ribKey;

    public FinancialAccount() {
    }

    /** RIB complet sur 23 chiffres : BBBBB GGGGG CCCCCCCCCCC KK. */
    public String getFullAccountNumber() {
        if (type != AccountType.BANK) {
            return null;
        }
        return String.valueOf(bankCode) + branchCode + accountNumber + ribKey;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCollectivityId() { return collectivityId; }
    public void setCollectivityId(String collectivityId) { this.collectivityId = collectivityId; }

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }

    public BigDecimal getInitialBalance() { return initialBalance; }
    public void setInitialBalance(BigDecimal initialBalance) { this.initialBalance = initialBalance; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public MobileProvider getProvider() { return provider; }
    public void setProvider(MobileProvider provider) { this.provider = provider; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public BankName getBankName() { return bankName; }
    public void setBankName(BankName bankName) { this.bankName = bankName; }

    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }

    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getRibKey() { return ribKey; }
    public void setRibKey(String ribKey) { this.ribKey = ribKey; }
}
