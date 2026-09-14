package mg.hei.prog3.agrifed.repository;

import mg.hei.prog3.agrifed.model.Payment;
import mg.hei.prog3.agrifed.model.PaymentMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PaymentRepository extends AbstractJdbcRepository<Payment> {

    public PaymentRepository(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate, "payments");
    }

    public List<Payment> findByCollectivityId(String collectivityId) {
        return query("SELECT * FROM payments WHERE collectivity_id = ?", collectivityId);
    }

    public List<Payment> findByMemberId(String memberId) {
        return query("SELECT * FROM payments WHERE member_id = ?", memberId);
    }

    public List<Payment> findByCollectivityIdAndPaymentDateBetween(String collectivityId, LocalDate from,
                                                                    LocalDate to) {
        return query("SELECT * FROM payments WHERE collectivity_id = ? AND payment_date BETWEEN ? AND ?",
                collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    public List<Payment> findByMemberIdAndCollectivityIdAndPaymentDateBetween(String memberId, String collectivityId,
                                                                              LocalDate from, LocalDate to) {
        return query("SELECT * FROM payments WHERE member_id = ? AND collectivity_id = ? "
                        + "AND payment_date BETWEEN ? AND ?",
                memberId, collectivityId, JdbcSupport.sqlDate(from), JdbcSupport.sqlDate(to));
    }

    @Override
    protected RowMapper<Payment> rowMapper() {
        return (rs, rowNum) -> {
            Payment payment = new Payment();
            payment.setId(rs.getString("id"));
            payment.setMemberId(rs.getString("member_id"));
            payment.setCollectivityId(rs.getString("collectivity_id"));
            payment.setAccountId(rs.getString("account_id"));
            payment.setAmount(rs.getBigDecimal("amount"));
            payment.setMethod(JdbcSupport.enumValue(rs, "method", PaymentMethod.class));
            payment.setPaymentDate(JdbcSupport.localDate(rs, "payment_date"));
            return payment;
        };
    }

    @Override
    protected Map<String, Object> columns(Payment entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", entity.getId());
        values.put("member_id", entity.getMemberId());
        values.put("collectivity_id", entity.getCollectivityId());
        values.put("account_id", entity.getAccountId());
        values.put("amount", entity.getAmount());
        values.put("method", JdbcSupport.name(entity.getMethod()));
        values.put("payment_date", JdbcSupport.sqlDate(entity.getPaymentDate()));
        return values;
    }

    @Override
    protected String getId(Payment entity) {
        return entity.getId();
    }
}
