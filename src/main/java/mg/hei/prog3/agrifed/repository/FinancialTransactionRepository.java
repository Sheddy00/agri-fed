package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.FinancialTransaction;
import mg.hei.prog3.agrifed.model.PaymentMethod;
import mg.hei.prog3.agrifed.model.TransactionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FinancialTransactionRepository extends AbstractJdbcRepository<FinancialTransaction> {

    public FinancialTransactionRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "financial_transactions");
    }

    public List<FinancialTransaction> findByCollectivityIdAndCreatedAtBetween(String collectivityId, LocalDate from,
                                                                              LocalDate to) {
        return query("SELECT * FROM financial_transactions WHERE collectivity_id = ? "
                        + "AND created_at BETWEEN ? AND ?",
                collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    public List<FinancialTransaction> findByAccountIdAndCreatedAtLessThanEqual(String accountId, LocalDate at) {
        return query("SELECT * FROM financial_transactions WHERE account_id = ? AND created_at <= ?",
                accountId, JdbcSupport.sqlDate(at));
    }

    @Override
    protected RowMapper<FinancialTransaction> rowMapper() {
        return (rs, rowNum) -> {
            FinancialTransaction transaction = new FinancialTransaction();
            transaction.setId(rs.getString("id"));
            transaction.setCollectivityId(rs.getString("collectivity_id"));
            transaction.setMemberId(rs.getString("member_id"));
            transaction.setAccountId(rs.getString("account_id"));
            transaction.setPaymentId(rs.getString("payment_id"));
            transaction.setAmount(rs.getBigDecimal("amount"));
            transaction.setType(JdbcSupport.enumValue(rs, "type", TransactionType.class));
            transaction.setMethod(JdbcSupport.enumValue(rs, "method", PaymentMethod.class));
            transaction.setLabel(rs.getString("label"));
            transaction.setCreatedAt(JdbcSupport.localDate(rs, "created_at"));
            return transaction;
        };
    }

    @Override
    protected Map<String, Object> columns(FinancialTransaction entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("member_id", entity.getMemberId());
        values.put("account_id", entity.getAccountId());
        values.put("payment_id", entity.getPaymentId());
        values.put("amount", entity.getAmount());
        values.put("type", JdbcSupport.name(entity.getType()));
        values.put("method", JdbcSupport.name(entity.getMethod()));
        values.put("label", entity.getLabel());
        values.put("created_at", JdbcSupport.sqlDate(entity.getCreatedAt()));
        return values;
    }

    @Override
    protected String getId(FinancialTransaction entity) {
        return entity.getId();
    }
}
