package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.AccountType;
import mg.hei.prog3.agrifed.model.BankName;
import mg.hei.prog3.agrifed.model.FinancialAccount;
import mg.hei.prog3.agrifed.model.MobileProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FinancialAccountRepository extends AbstractJdbcRepository<FinancialAccount> {

    public FinancialAccountRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "financial_accounts");
    }

    public List<FinancialAccount> findByCollectivityId(String collectivityId) {
        return query("SELECT * FROM financial_accounts WHERE collectivity_id = ?", collectivityId);
    }

    public boolean existsByCollectivityIdAndType(String collectivityId, AccountType type) {
        return queryExists("collectivity_id = ? AND type = ?", collectivityId, JdbcSupport.name(type));
    }

    @Override
    protected RowMapper<FinancialAccount> rowMapper() {
        return (rs, rowNum) -> {
            FinancialAccount account = new FinancialAccount();
            account.setId(rs.getString("id"));
            account.setCollectivityId(rs.getString("collectivity_id"));
            account.setType(JdbcSupport.enumValue(rs, "type", AccountType.class));
            account.setInitialBalance(rs.getBigDecimal("initial_balance"));
            account.setHolderName(rs.getString("holder_name"));
            account.setProvider(JdbcSupport.enumValue(rs, "provider", MobileProvider.class));
            account.setPhoneNumber(rs.getString("phone_number"));
            account.setBankName(JdbcSupport.enumValue(rs, "bank_name", BankName.class));
            account.setBankCode(rs.getString("bank_code"));
            account.setBranchCode(rs.getString("branch_code"));
            account.setAccountNumber(rs.getString("account_number"));
            account.setRibKey(rs.getString("rib_key"));
            return account;
        };
    }

    @Override
    protected Map<String, Object> columns(FinancialAccount entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("type", JdbcSupport.name(entity.getType()));
        values.put("initial_balance", entity.getInitialBalance());
        values.put("holder_name", entity.getHolderName());
        values.put("provider", JdbcSupport.name(entity.getProvider()));
        values.put("phone_number", entity.getPhoneNumber());
        values.put("bank_name", JdbcSupport.name(entity.getBankName()));
        values.put("bank_code", entity.getBankCode());
        values.put("branch_code", entity.getBranchCode());
        values.put("account_number", entity.getAccountNumber());
        values.put("rib_key", entity.getRibKey());
        return values;
    }

    @Override
    protected String getId(FinancialAccount entity) {
        return entity.getId();
    }
}
